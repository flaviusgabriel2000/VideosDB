package solver;

import common.Constants;
import entertainment.Season;
import fileio.UserInputData;
import fileio.Writer;
import org.json.simple.JSONObject;
import solver.video.Movie;
import solver.video.Serial;
import utils.Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("ConstantConditions")
public class User {
    /**
     * Information about an user, retrieved from parsing the input test files
     */
    private final UserInputData data;
    /**
     * A map of all the movies rated by this User and
     * the rating given for every movie
     */
    private final Map<String, Double> moviesRatings;
    /**
     * A map of all the serials rated by this User and
     * the seasons rated
     */
    private final Map<String, ArrayList<Integer>> ratedSerials;
    /**
     * The number of ratings given by this User
     */
    private int noOfRatings;

    public User(final UserInputData data) {
        this.data = data;
        this.moviesRatings = new HashMap<String, Double>();
        this.ratedSerials = new HashMap<String, ArrayList<Integer>>();
        this.noOfRatings = 0;
    }

    /**
     *
     * @param fileWriter writer
     * @param id of the action
     * @param title of the video
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject favorite(final Writer fileWriter, final int id,
                               final String title) throws IOException {
        JSONObject object;
        if (data.getHistory().containsKey(title)) {
            if (data.getFavoriteMovies().contains(title)) {
                object = fileWriter.writeFile(id, "", "error -> "
                        + title + " is already in favourite list");
            } else {
                data.getFavoriteMovies().add(title);
                object = fileWriter.writeFile(id, "", "success -> "
                        + title + " was added as favourite");
            }
        } else {
            object = fileWriter.writeFile(id, "", "error -> " + title + " is not seen");
        }
        return object;
    }

    /**
     *
     * @param fileWriter writer
     * @param id of the action
     * @param title of the video
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject view(final Writer fileWriter, final int id,
                           final String title) throws IOException {
        JSONObject object;
        if (data.getHistory().containsKey(title)) {
            data.getHistory().put(title, data.getHistory().get(title) + 1);
            object = fileWriter.writeFile(id,  "", "success -> "
                    + title + " was viewed with total views of " + data.getHistory().get(title));
        } else {
            data.getHistory().put(title, 1);
            object = fileWriter.writeFile(id,  "", "success -> "
                    + title + " was viewed with total views of 1");
        }
        return object;
    }

    /**
     *
     * @param fileWriter writer
     * @param id of the action
     * @param title of the video
     * @param season to be rated
     * @param grade given by the user
     * @param currentSeason to be rated
     * @param type of the video (movie or serial)
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject rating(final Writer fileWriter, final int id,
                             final String title, final Season season, final Double grade,
                             final int currentSeason, final String type,
                             final ArrayList<Movie> movies,
                             final ArrayList<Serial> serials) throws IOException {
        JSONObject object = null;
        if (!data.getHistory().containsKey(title)) {
            object = fileWriter.writeFile(id,  "", "error -> "
                    + title + " is not seen");
        } else if (type.equalsIgnoreCase(Constants.MOVIE)) {
            if (moviesRatings.containsKey(title)) {
                object = fileWriter.writeFile(id,  "", "error -> "
                        + title + " has been already rated");
            } else {
                this.moviesRatings.put(title, grade);
                this.noOfRatings++;
                object = fileWriter.writeFile(id,  "", "success -> "
                        + title + " was rated with " + grade + " by " + data.getUsername());
                Utils.getMovieRef(movies, title).incrementNoOfRatings();
                Utils.getMovieRef(movies, title).addGrade(grade);
                Utils.getMovieRef(movies, title).updateRating();
            }
        } else if (type.equalsIgnoreCase(Constants.SERIAL)) {
            if (this.ratedSerials.get(title) == null) {
                ArrayList<Integer> temp = new ArrayList<Integer>();
                temp.add(currentSeason);
                this.ratedSerials.put(title, temp);
                season.getRatings().add(grade);
                this.noOfRatings++;
                object = fileWriter.writeFile(id,  "", "success -> "
                        + title + " was rated with " + grade + " by " + data.getUsername());
                Utils.getSerialRef(serials, title).updateRating();
            } else if (ratedSerials.get(title).contains(currentSeason)) {
                object = fileWriter.writeFile(id,  "", "error -> "
                        + title + " has been already rated");
            } else {
                this.ratedSerials.get(title).add(currentSeason);
                season.getRatings().add(grade);
                this.noOfRatings++;
                object = fileWriter.writeFile(id,  "", "success -> "
                        + title + " was rated with " + grade + " by " + data.getUsername());
                Utils.getSerialRef(serials, title).updateRating();
            }
        }

        return object;
    }

    /**
     *  Get data about this User
     */
    public UserInputData getData() {
        return data;
    }

    /**
     * Get the number of ratings given by this User
     */
    public int getNoOfRatings() {
        return noOfRatings;
    }
}
