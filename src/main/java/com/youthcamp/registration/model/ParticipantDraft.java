package com.youthcamp.registration.model;

public record ParticipantDraft(
        String fullName,
        Integer age,
        Sex sex,
        String contactNumber,
        Boolean basketball,
        Boolean volleyball,
        Boolean chess,
        Boolean broughtRice,
        Long teamId
) {
    public ParticipantDraft(
            String fullName,
            Integer age,
            Sex sex,
            String contactNumber,
            Boolean basketball,
            Boolean volleyball,
            Boolean chess
    ) {
        this(fullName, age, sex, contactNumber, basketball, volleyball, chess, false, null);
    }

    public ParticipantDraft(
            String fullName,
            Integer age,
            Sex sex,
            String contactNumber,
            Boolean basketball,
            Boolean volleyball,
            Boolean chess,
            Long teamId
    ) {
        this(fullName, age, sex, contactNumber, basketball, volleyball, chess, false, teamId);
    }

    public static ParticipantDraft from(Participant participant) {
        return new ParticipantDraft(
                participant.fullName(),
                participant.age(),
                participant.sex(),
                participant.contactNumber(),
                participant.basketball(),
                participant.volleyball(),
                participant.chess(),
                participant.broughtRice(),
                participant.teamId()
        );
    }
}
