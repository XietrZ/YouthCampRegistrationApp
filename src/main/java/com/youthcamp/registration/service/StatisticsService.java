package com.youthcamp.registration.service;

import com.youthcamp.registration.model.DashboardSummary;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.SportsStatistics;
import com.youthcamp.registration.repository.ParticipantRepository;

public class StatisticsService {

    private final ParticipantRepository participantRepository;

    public StatisticsService(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    public DashboardSummary dashboardSummary() {
        return new DashboardSummary(
                participantRepository.countAll(),
                participantRepository.countBySex(Sex.MALE),
                participantRepository.countBySex(Sex.FEMALE),
                participantRepository.countSport("basketball", true),
                participantRepository.countSport("volleyball", true),
                participantRepository.countSport("chess", true),
                participantRepository.findRecent(8)
        );
    }

    public SportsStatistics sportsStatistics() {
        return new SportsStatistics(
                participantRepository.countBySex(Sex.MALE),
                participantRepository.countBySex(Sex.FEMALE),
                participantRepository.countSport("basketball", true),
                participantRepository.countSport("basketball", false),
                participantRepository.countSport("volleyball", true),
                participantRepository.countSport("volleyball", false),
                participantRepository.countSport("chess", true),
                participantRepository.countSport("chess", false),
                participantRepository.countChessBySex(Sex.MALE, true),
                participantRepository.countChessBySex(Sex.FEMALE, true)
        );
    }
}
