package com.crio.qcontest.services;

 import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import javax.management.RuntimeErrorException;
import com.crio.qcontest.entities.Contest;
import com.crio.qcontest.entities.Contestant;
import com.crio.qcontest.entities.DifficultyLevel;
import com.crio.qcontest.entities.Question;
import com.crio.qcontest.entities.User;
import com.crio.qcontest.repositories.IContestRepository;
import com.crio.qcontest.repositories.IContestantRepository;
import com.crio.qcontest.repositories.IQuestionRepository;
import com.crio.qcontest.repositories.IUserRepository;

public class ContestService{
    private final IContestantRepository contestantRepository;
    private final IContestRepository contestRepository;
    private final IQuestionRepository questionRepository;
    private final IUserRepository userRepository;

    public ContestService(IContestantRepository contestantRepository, IContestRepository contestRepository,
            IQuestionRepository questionRepository, IUserRepository userRepository) {
        this.contestantRepository = contestantRepository;
        this.contestRepository = contestRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new contest with specified parameters.
     * @param name Name of the contest.
     * @param level Difficulty level of the contest.
     * @param userId ID of the user creating the contest.
     * @param numOfQuestions Number of questions in the contest.
     * @return Created Contest object.
     * @throws RuntimeException if user is not found or requested questions cannot be fulfilled.
     */
    public Contest createContest(String name, DifficultyLevel level, Long userId, Integer numOfQuestions) {
        
        //first get the userId who want to create the contest. orElse(null) sets the value to null if user not found of the given id
        User creator=userRepository.findById(userId).orElse(null);
        if(creator==null){
            throw new RuntimeException("User with an id: "+userId + " not found!");
        }

        //now filtering out the questions of given difficult levels
        List<Question> availableQuestions=questionRepository.findByDifficultyLevel(level);

        //now check wheter the questions are enough for the contest or not . the numofquestion parameter sets the no.of questions in a contest
        if(availableQuestions.size()<numOfQuestions){
            throw new RuntimeException("Requested number of questions: "+ numOfQuestions+ " cannot be fulfilled!");
        }
        
        //now if the the noofquestions value is set to less than the size of available questions then we have to filter some questions out
        //this sublist method will filter out the questions . ie if total questions needed is 5 and no.of available question is 7,
        //then this sublist method will take the first 5 questions only.
        List<Question> questions=availableQuestions.subList(0, numOfQuestions);

        //now we can create the contest as we have userId and list of questions which we got with the help of no.ofQuestions.
         Contest newContest=new Contest(name,level,creator,questions);

         //save the question in repository and return the contest
         Contest contest=contestRepository.save(newContest);
         return contest;
    }

    // https://www.codespeedy.com/how-to-randomly-select-items-from-a-list-in-java/
    private List<Question> pickRandomQuestions(List<Question> questionList, Integer numQuestions){
        Random rand = new Random(); // object of Random class.
       //temporary list to hold selected items.
        List<Question> tempList = new ArrayList<>(); 
        for (int i = 0; i < numQuestions; i++) { 
            int randomIndex = rand.nextInt(questionList.size());
            // the loop check on repetition of elements
            while(tempList.contains(questionList.get(randomIndex))){
                randomIndex = rand.nextInt(questionList.size());
            }
            tempList.add(questionList.get(randomIndex)); 
        } 
        return tempList; 
    }

    /**
     * Retrieves a list of contests filtered by difficulty level.
     * @param level Difficulty level filter (can be null).
     * @return List of contests filtered by difficulty level.
     */
    public List<Contest> listContests(DifficultyLevel level) {
       
       if(level==null){
        return contestRepository.findAll();
       }
       return contestRepository.findByDifficultyLevel(level);
    }

    /**
     * Registers a user as a contestant for a contest.
     * @param contestId ID of the contest.
     * @param userId ID of the user registering for the contest.
     * @return Registered Contestant object.
     * @throws RuntimeException if contest or user is not found.
     */
    public Contestant attendContest(Long contestId, Long userId) {
        //here fetch the contest with the help of contestId. first contest is fetched and validated
        //because if first user is created and validated the test case for no contest id will fail 
        //because it will return the contestant instanse with userId as it is not null.
        Contest contest=contestRepository.findById(contestId).orElse(null);
        if(contest==null){
            throw new RuntimeException("Contest with an id " + contestId + " not found!");
        }

        //here fetch the user with the help of user Id.
        User user=userRepository.findById(userId).orElse(null);
        if(user==null){
            throw new RuntimeException("User with an id " + userId + " not found!");
        }

        //create contestant object , save in repository and return it.
        Contestant newContestant=new Contestant(user, contest);
        Contestant contestant=contestantRepository.save(newContestant);

        return contestant;
    }

    /**
     * Withdraws a contestant from a contest.
     * @param contestId ID of the contest.
     * @param userId ID of the user withdrawing from the contest.
     * @return True if contestant is successfully withdrawn, false otherwise.
     * @throws RuntimeException if contestant is not found.
     */
    public Boolean withdrawContest(Long contestId, Long userId) {
        //check whether the user is present or not in the contestant repository."!" is used because if no user found then throw exception
        if(!contestantRepository.exists(contestId, userId)){
            throw new RuntimeException("Contestant not found!");
        }

        //delete the contestant
        contestantRepository.deleteById(contestId, userId);

        //again check whether the contestant exists or not after deleting the contestant. "!" is used because it will give false which will be converted to true.
        return !contestantRepository.exists(contestId, userId);
    }

    /**
     * Executes a contest by selecting random questions for contestants and updating scores.
     * @param contestId ID of the contest.
     * @param userId ID of the user running the contest (contest creator).
     * @throws RuntimeException if contest is not found or user is not the creator.
     */
    public void runContest(Long contestId, Long userId) {
        // Check if contest is valid as per the required conditions.
        Contest contest = contestRepository.findById(contestId).orElseThrow(() -> new RuntimeException("Contest with an id "+contestId+" not found!"));
        if(!contest.getCreator().getId().equals(userId)){
            throw new RuntimeException("Only the contest creator can run the contest!");
        }
        // Get all the contestants who registered for the given contest.
        List<Contestant> contestantList = contestantRepository.findByContestId(contestId);
        // For each contestant,
        contestantList.forEach((contestant)-> {
            // Select random questions from the contest which will be considered as solved by the contestant.
            List<Question> solvedQuestionsList = pickRandomQuestions(contest.getQuestions(),getRandomNumberInRange(0,contest.getQuestions().size()));
            // Store the solved questions in the contestant.
            solvedQuestionsList.forEach((question)->{
                contestant.addQuestion(question);
            });
            User user = contestant.getUser();
            // Generate new totalScore for the user as per the recently solved questions.
            int newScore = contestant.getTotalScore() + user.getScore() - contest.getLevel().getWeight();
            // Update the totalscore of the user.
            user.setScore(newScore);
        });
    }

    // https://mkyong.com/java/java-generate-random-integers-in-a-range/
    private int getRandomNumberInRange(int min, int max) {
		Random r = new Random();
		return r.ints(min, (max + 1)).findFirst().getAsInt();
	}

    /**
     * Retrieves contest history sorted by contestant scores.
     * @param contestId ID of the contest.
     * @return List of contestants sorted by total score in descending order.
     * @throws RuntimeException if contest is not found.
     */
    public List<Contestant> contestHistory(Long contestId) {
        //use the contestId to fetch the contest first from contest repository and validate it.
        Contest contestOccur=contestRepository.findById(contestId).orElse(null);

        if(contestOccur==null){
            throw new RuntimeException("Contest with an id "+ contestId +" not found!");
        }

        //here we use the contestId to fetch the list of contestant from contestantRepository.
        List<Contestant> contestants=contestantRepository.findByContestId(contestId);

        //here we sorted the contestants on the basis of descending order of of score using a comparator and after sorting we returned the list.
        contestants.sort((c1,c2) -> Integer.compare(c2.getTotalScore(), c1.getTotalScore()));
        return contestants;
    }  
}