package com.crio.qcontest.services;

 import java.util.Collections;
import java.util.List;

import com.crio.qcontest.entities.DifficultyLevel;
import com.crio.qcontest.entities.Question;
import com.crio.qcontest.repositories.IQuestionRepository;
import com.crio.qcontest.repositories.QuestionRepository;

public class QuestionService{

    private final IQuestionRepository questionRepository;

    public QuestionService(IQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /**
     * Creates a new question with specified parameters.
     * @param title Title of the question.
     * @param level Difficulty level of the question.
     * @param difficultyScore Difficulty score of the question.
     * @return Created Question object..
     */
    public Question createQuestion(String title,DifficultyLevel level, Integer difficultyScore) {
        //calls the normal parameter constructor for object creation of question
        Question newQuestion=new Question(title,level,difficultyScore);
        //interface which was declared and intialized internally uses the subclass instanse.
        //it calls the save method which takes the question instanse passed in method and an counter variable and calls the instance parameter constructor.
        //then while putting in map it checks the id of the question. the map act as a datbase checks if id present then question not added or else added and the question is returned
        Question question=questionRepository.save(newQuestion);
        //return the saved question in repo class back.
        return question;
    }

    /**
     * Retrieves a list of questions filtered by difficulty level.
     * @param level Difficulty level filter (can be null).
     * @return List of questions filtered by difficulty level.
     */
    public List<Question> listQuestions(DifficultyLevel level) {
        //return Collections.emptyList();
        //return all question if level==null, if this is not written it will return an empty list as all the data will be filtered.
        if(level==null){
            return questionRepository.findAll();
        }
        //return the question list based on difficulty.
        return questionRepository.findByDifficultyLevel(level);
    }
}