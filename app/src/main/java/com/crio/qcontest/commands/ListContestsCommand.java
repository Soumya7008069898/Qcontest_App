package com.crio.qcontest.commands;

import java.util.List;

import com.crio.qcontest.entities.Contest;
import com.crio.qcontest.entities.DifficultyLevel;
import com.crio.qcontest.services.ContestService;

public class ListContestsCommand implements ICommand {

    private final ContestService contestService;

    public ListContestsCommand(ContestService contestService) {
        this.contestService = contestService;
    }

    @Override
    public void invoke(List<String> tokens) {
        String level=tokens.get(1);
        List<Contest> contests=contestService.listContests(DifficultyLevel.valueOf(level));
        //toString() to pass the test. toString() can be used directly with list.
        String allContest=contests.toString();
        System.out.println(allContest);
    }
    
}
