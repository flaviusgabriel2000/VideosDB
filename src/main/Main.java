package main;

import checker.Checkstyle;
import checker.Checker;
import common.Constants;
import entertainment.Season;
import fileio.ActionInputData;
import fileio.Input;
import fileio.InputLoader;
import fileio.Writer;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import solver.User;
import solver.actions.Actor;
import solver.actions.Query;
import solver.actions.Recommendation;
import solver.video.Movie;
import solver.video.Serial;
import utils.Utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The entry point to this homework. It runs the checker that tests your implementation.
 */
@SuppressWarnings("ConstantConditions")
public final class Main {
    /**
     * for coding style
     */
    private Main() {
    }

    /**
     * Call the main checker and the coding style checker
     * @param args from command line
     * @throws IOException in case of exceptions to reading / writing
     */
    public static void main(final String[] args) throws IOException {
        File directory = new File(Constants.TESTS_PATH);
        Path path = Paths.get(Constants.RESULT_PATH);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        File outputDirectory = new File(Constants.RESULT_PATH);

        Checker checker = new Checker();
        checker.deleteFiles(outputDirectory.listFiles());

        for (File file : Objects.requireNonNull(directory.listFiles())) {

            String filepath = Constants.OUT_PATH + file.getName();
            File out = new File(filepath);
            boolean isCreated = out.createNewFile();
            if (isCreated) {
                action(file.getAbsolutePath(), filepath);
            }
        }

        checker.iterateFiles(Constants.RESULT_PATH, Constants.REF_PATH, Constants.TESTS_PATH);
        Checkstyle test = new Checkstyle();
        test.testCheckstyle();
    }

    /**
     * @param filePath1 for input file
     * @param filePath2 for output file
     * @throws IOException in case of exceptions to reading / writing
     */
    public static void action(final String filePath1,
                              final String filePath2) throws IOException {
        InputLoader inputLoader = new InputLoader(filePath1);
        Input input = inputLoader.readData();

        Writer fileWriter = new Writer(filePath2);
        JSONArray arrayResult = new JSONArray();
        JSONObject object = null;
        ArrayList<User> users = Utils.initUsersDatabase(input);
        ArrayList<Movie> movies = Utils.initMoviesDatabase(input);
        ArrayList<Serial> serials = Utils.initSerialDatabase(input);
        ArrayList<Actor> actors = Utils.initActorsDatabase(input);


        for (ActionInputData action : input.getCommands()) {
            int actionId = action.getActionId();
            String title = action.getTitle();
            String type = action.getType();
            String sortType = action.getSortType();
            String criteria = action.getCriteria();
            String objectType = action.getObjectType();
            List<List<String>> filters = action.getFilters();

            if (action.getActionType().equalsIgnoreCase(Constants.COMMAND)) {
                User user = Utils.getUserRef(users, action.getUsername());

                if (type.equalsIgnoreCase(Constants.FAVORITE)) {
                    object = user.favorite(fileWriter, actionId, title);
                }
                if (type.equalsIgnoreCase(Constants.VIEW)) {
                    if (Utils.isMovie(input, title)) {
                        Utils.getMovieRef(movies, title).incrementViews();
                    } else {
                        Utils.getSerialRef(serials, title).incrementViews();
                    }
                    object = user.view(fileWriter, actionId, title);
                }
                if (type.equalsIgnoreCase(Constants.RATING)) {
                    if (action.getSeasonNumber() == 0) {
                        object = user.rating(fileWriter, actionId, title, null, action.getGrade(),
                                0, Constants.MOVIE, movies, serials);
                    } else {
                        Season season = Utils.getSeasonToBeRated(input, title,
                                action.getSeasonNumber());
                        object = user.rating(fileWriter, actionId,
                                title, season, action.getGrade(), action.getSeasonNumber(),
                                Constants.SERIAL, movies, serials);
                    }
                }
                arrayResult.add(object);
            }
            if (action.getActionType().equalsIgnoreCase(Constants.QUERY)) {
                Query query = new Query(users, actors, movies, serials);
                if (criteria.equalsIgnoreCase(Constants.AVERAGE)) {
                    object = query.actorsAverage(fileWriter, actionId,
                            action.getNumber(), sortType);
                }
                if (criteria.equalsIgnoreCase(Constants.AWARDS)) {
                    object = query.actorsAwards(fileWriter, actionId,
                            filters.get(Constants.AWARDS_IDX), sortType);
                }
                if (criteria.equalsIgnoreCase(Constants.FILTER_DESCRIPTIONS)) {
                    object = query.actorsFilterDescription(fileWriter, actionId,
                            filters.get(Constants.WORDS_IDX), sortType);
                }
                if (criteria.equalsIgnoreCase(Constants.RATINGS)) {
                    object = query.videosRating(fileWriter,
                            objectType, actionId, filters,
                            sortType, action.getNumber());
                }
                if (criteria.equalsIgnoreCase(Constants.FAVORITE)) {
                    object = query.videosFavorite(fileWriter, objectType,
                            actionId, filters,
                            sortType, action.getNumber());
                }
                if (criteria.equalsIgnoreCase(Constants.LONGEST)) {
                    object = query.videosLongest(fileWriter, objectType,
                            actionId, filters,
                            sortType, action.getNumber());
                }
                if (criteria.equalsIgnoreCase(Constants.MOST_VIEWED)) {
                    object = query.videosMostViewed(fileWriter, objectType,
                             actionId, filters,
                             sortType, action.getNumber());
                }
                if (criteria.equalsIgnoreCase(Constants.NUM_RATINGS)) {
                    object = query.usersNoOfRatings(fileWriter, actionId,
                            sortType, action.getNumber());
                }
                arrayResult.add(object);
            }
            if (action.getActionType().equalsIgnoreCase(Constants.RECOMMENDATION)) {
                Recommendation recomm = new Recommendation(users, movies, serials);
                User user = Utils.getUserRef(users, action.getUsername());

                if (type.equalsIgnoreCase(Constants.STANDARD)) {
                    object = recomm.standardRec(fileWriter, actionId, user);
                }
                if (type.equalsIgnoreCase(Constants.BEST_UNSEEN)) {
                    object = recomm.bestUnseenRec(fileWriter, actionId, user);
                }
                if (type.equalsIgnoreCase(Constants.POPULAR)) {
                    object = recomm.popularRec(fileWriter, actionId, user);
                }
                if (type.equalsIgnoreCase(Constants.FAVORITE)) {
                    object = recomm.favoriteRec(fileWriter, actionId, user);
                }
                if (type.equalsIgnoreCase(Constants.SEARCH)) {
                    object = recomm.searchRec(fileWriter, actionId, user, action.getGenre());
                }
                arrayResult.add(object);
            }
        }
        fileWriter.closeJSON(arrayResult);
    }
}
