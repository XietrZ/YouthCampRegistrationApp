package com.youthcamp.registration.service;

import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.Team;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class TeamAssigner {

    private TeamAssigner() {
    }

    public static Map<Long, Long> assign(List<Participant> participants, List<Team> teams) {
        List<Team> orderedTeams = teams.stream()
                .sorted(Comparator.comparingInt(Team::teamNumber))
                .toList();
        List<TeamBucket> buckets = orderedTeams.stream().map(TeamBucket::new).toList();

        for (List<Participant> group : sportBuckets(participants)) {
            group.sort(Comparator.comparing(Participant::id));
            for (Participant participant : group) {
                smallestTeam(buckets).add(participant);
            }
        }

        correct(buckets, participant -> Boolean.TRUE.equals(participant.basketball()));
        correct(buckets, participant -> Boolean.TRUE.equals(participant.volleyball()));
        correct(buckets, participant -> Boolean.TRUE.equals(participant.chess()));
        correct(buckets, participant -> participant.sex() == Sex.MALE);
        correct(buckets, participant -> participant.sex() == Sex.FEMALE);
        correct(buckets, participant -> true);

        Map<Long, Long> assignments = new LinkedHashMap<>();
        for (TeamBucket bucket : buckets) {
            for (Participant participant : bucket.members) {
                assignments.put(participant.id(), bucket.team.id());
            }
        }
        return assignments;
    }

    private static List<List<Participant>> sportBuckets(List<Participant> participants) {
        List<List<Participant>> buckets = new ArrayList<>();
        buckets.add(filter(participants, Sex.MALE, true, true, true));
        buckets.add(filter(participants, Sex.MALE, true, true, false));
        buckets.add(filter(participants, Sex.MALE, true, false, true));
        buckets.add(filter(participants, Sex.MALE, true, false, false));
        buckets.add(filter(participants, Sex.FEMALE, false, true, true));
        buckets.add(filter(participants, Sex.FEMALE, false, true, false));
        buckets.add(filter(participants, Sex.FEMALE, false, false, true));
        buckets.add(filter(participants, Sex.FEMALE, false, false, false));
        return buckets;
    }

    private static List<Participant> filter(
            List<Participant> participants,
            Sex sex,
            boolean basketballBucket,
            boolean sportYes,
            boolean chessYes
    ) {
        List<Participant> matches = new ArrayList<>();
        for (Participant participant : participants) {
            if (participant.sex() != sex) {
                continue;
            }
            boolean sport = basketballBucket
                    ? Boolean.TRUE.equals(participant.basketball())
                    : Boolean.TRUE.equals(participant.volleyball());
            if (sport == sportYes && Boolean.TRUE.equals(participant.chess()) == chessYes) {
                matches.add(participant);
            }
        }
        return matches;
    }

    private static TeamBucket smallestTeam(List<TeamBucket> buckets) {
        return buckets.stream()
                .min(Comparator.comparingInt(TeamBucket::size).thenComparingInt(bucket -> bucket.team.teamNumber()))
                .orElseThrow();
    }

    private static void correct(List<TeamBucket> buckets, Predicate<Participant> group) {
        for (int attempt = 0; attempt < 400; attempt++) {
            int max = buckets.stream().mapToInt(bucket -> bucket.count(group)).max().orElse(0);
            int min = buckets.stream().mapToInt(bucket -> bucket.count(group)).min().orElse(0);
            if (max - min <= 1) {
                return;
            }
            TeamBucket heavy = buckets.stream()
                    .filter(bucket -> bucket.count(group) == max)
                    .min(Comparator.comparingInt(bucket -> bucket.team.teamNumber()))
                    .orElseThrow();
            TeamBucket light = buckets.stream()
                    .filter(bucket -> bucket.count(group) == min)
                    .min(Comparator.comparingInt(bucket -> bucket.team.teamNumber()))
                    .orElseThrow();
            if (!swapToBalance(buckets, heavy, light, group)) {
                return;
            }
        }
    }

    private static boolean swapToBalance(
            List<TeamBucket> buckets,
            TeamBucket heavy,
            TeamBucket light,
            Predicate<Participant> group
    ) {
        List<Participant> heavyMembers = heavy.members.stream()
                .sorted(Comparator.comparing(Participant::id))
                .toList();
        List<Participant> lightMembers = light.members.stream()
                .sorted(Comparator.comparing(Participant::id))
                .toList();
        for (Participant outgoing : heavyMembers) {
            if (!group.test(outgoing)) {
                continue;
            }
            for (Participant incoming : lightMembers) {
                if (group.test(incoming)) {
                    continue;
                }
                if (swapKeepsFairness(buckets, heavy, light, outgoing, incoming, group)) {
                    heavy.replace(outgoing, incoming);
                    light.replace(incoming, outgoing);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean swapKeepsFairness(
            List<TeamBucket> buckets,
            TeamBucket heavy,
            TeamBucket light,
            Participant outgoing,
            Participant incoming,
            Predicate<Participant> group
    ) {
        heavy.replace(outgoing, incoming);
        light.replace(incoming, outgoing);
        boolean improved = spread(buckets, group) <= 1 || spread(buckets, group) < previousSpread(buckets, group, heavy, light, outgoing, incoming);
        boolean othersOk = spread(buckets, participant -> Boolean.TRUE.equals(participant.basketball())) <= 1
                && spread(buckets, participant -> Boolean.TRUE.equals(participant.volleyball())) <= 1
                && spread(buckets, participant -> Boolean.TRUE.equals(participant.chess())) <= 1
                && spread(buckets, participant -> participant.sex() == Sex.MALE) <= 1
                && spread(buckets, participant -> participant.sex() == Sex.FEMALE) <= 1
                && spread(buckets, participant -> true) <= 1;
        heavy.replace(incoming, outgoing);
        light.replace(outgoing, incoming);
        return improved && othersOk || spreadAfter(buckets, heavy, light, outgoing, incoming, group) < spread(buckets, group)
                && noGroupWorsens(buckets, heavy, light, outgoing, incoming);
    }

    private static int previousSpread(
            List<TeamBucket> buckets,
            Predicate<Participant> group,
            TeamBucket heavy,
            TeamBucket light,
            Participant outgoing,
            Participant incoming
    ) {
        return spread(buckets, group);
    }

    private static int spreadAfter(
            List<TeamBucket> buckets,
            TeamBucket heavy,
            TeamBucket light,
            Participant outgoing,
            Participant incoming,
            Predicate<Participant> group
    ) {
        heavy.replace(outgoing, incoming);
        light.replace(incoming, outgoing);
        int value = spread(buckets, group);
        heavy.replace(incoming, outgoing);
        light.replace(outgoing, incoming);
        return value;
    }

    private static boolean noGroupWorsens(
            List<TeamBucket> buckets,
            TeamBucket heavy,
            TeamBucket light,
            Participant outgoing,
            Participant incoming
    ) {
        int basketball = spread(buckets, participant -> Boolean.TRUE.equals(participant.basketball()));
        int volleyball = spread(buckets, participant -> Boolean.TRUE.equals(participant.volleyball()));
        int chess = spread(buckets, participant -> Boolean.TRUE.equals(participant.chess()));
        int male = spread(buckets, participant -> participant.sex() == Sex.MALE);
        int female = spread(buckets, participant -> participant.sex() == Sex.FEMALE);
        int size = spread(buckets, participant -> true);
        heavy.replace(outgoing, incoming);
        light.replace(incoming, outgoing);
        boolean ok = spread(buckets, participant -> Boolean.TRUE.equals(participant.basketball())) <= Math.max(1, basketball)
                && spread(buckets, participant -> Boolean.TRUE.equals(participant.volleyball())) <= Math.max(1, volleyball)
                && spread(buckets, participant -> Boolean.TRUE.equals(participant.chess())) <= Math.max(1, chess)
                && spread(buckets, participant -> participant.sex() == Sex.MALE) <= Math.max(1, male)
                && spread(buckets, participant -> participant.sex() == Sex.FEMALE) <= Math.max(1, female)
                && spread(buckets, participant -> true) <= Math.max(1, size);
        heavy.replace(incoming, outgoing);
        light.replace(outgoing, incoming);
        return ok;
    }

    private static int spread(List<TeamBucket> buckets, Predicate<Participant> group) {
        int max = buckets.stream().mapToInt(bucket -> bucket.count(group)).max().orElse(0);
        int min = buckets.stream().mapToInt(bucket -> bucket.count(group)).min().orElse(0);
        return max - min;
    }

    private static final class TeamBucket {
        private final Team team;
        private final List<Participant> members = new ArrayList<>();

        private TeamBucket(Team team) {
            this.team = team;
        }

        private void add(Participant participant) {
            members.add(participant);
        }

        private void replace(Participant current, Participant replacement) {
            int index = members.indexOf(current);
            if (index >= 0) {
                members.set(index, replacement);
            }
        }

        private int size() {
            return members.size();
        }

        private int count(Predicate<Participant> group) {
            int total = 0;
            for (Participant participant : members) {
                if (group.test(participant)) {
                    total++;
                }
            }
            return total;
        }
    }
}
