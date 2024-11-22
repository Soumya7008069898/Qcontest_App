package com.crio.qcontest.commands;

import java.util.List;

import com.crio.qcontest.entities.Contestant;
import com.crio.qcontest.entities.Question;
import com.crio.qcontest.services.ContestService;

public class ContestHistoryCommand implements ICommand {

    private final ContestService contestService;

    public ContestHistoryCommand(ContestService contestService) {
        this.contestService = contestService;
    }

    @Override
    public void invoke(List<String> tokens) {
    //     Long contestId=Long.valueOf(tokens.get(1));
    //     List<Contestant> contestants=contestService.contestHistory(contestId);

    //     for (Contestant contestant : contestants) {
    //         int solvedQuestionsCount = contestant.getSolvedQuestions().size();  // Get the count of solved questions
    //         // Make sure there's no extra space between score and square brackets
    //         System.out.println(contestant.getUser().getName() + " : " + 
    //                            contestant.getTotalScore() + " [" + 
    //                            solvedQuestionsCount + "]");
    //     }
    // 
    Long contestId = Long.valueOf(tokens.get(1));  // Get the contestId from tokens
    List<Contestant> contestants = contestService.contestHistory(contestId);  // Fetch sorted contestants

    // Iterate through each contestant and display their details
    for (Contestant contestant : contestants) {
        int totalScore = contestant.getTotalScore();  // Get the contestant's total score
        // Get the question IDs for the solved questions
        List<Question> solvedQuestions = contestant.getSolvedQuestions();

        // Create a string to hold the question IDs
        StringBuilder questionIds = new StringBuilder();
        for (Question question : solvedQuestions) {
            questionIds.append(question.getId()).append(" ");  // Append each question's ID
        }
        
        // Trim the trailing space and format the output as expected
        System.out.println(contestant.getUser().getName() + " : " + totalScore + " [" + questionIds.toString().trim() + "]");
    }
  }
}
