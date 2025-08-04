package utils;

import actor.ActorsAwards;
import common.Constants;
import entertainment.Genre;
import entertainment.Season;
import fileio.ActorInputData;
import fileio.Input;
import fileio.MovieInputData;
import fileio.SerialInputData;
import fileio.UserInputData;
import fileio.Writer;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import solver.User;
import solver.actions.Actor;
import solver.video.Movie;
import solver.video.Serial;


import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The class contains static methods that helps with parsing.
 *
 * We suggest you add your static methods here or in a similar class.
 */
@SuppressWarnings("ALL")
public final class Utils {
    /**
     * for coding style
     */
    private Utils() {
    }

    /**
     * Transforms a string into an enum
     * @param genre of video
     * @return an Genre Enum
     */
    public static Genre stringToGenre(final String genre) {
        return switch (genre.toLowerCase()) {
            case "action" -> Genre.ACTION;
            case "adventure" -> Genre.ADVENTURE;
            case "drama" -> Genre.DRAMA;
            case "comedy" -> Genre.COMEDY;
            case "crime" -> Genre.CRIME;
            case "romance" -> Genre.ROMANCE;
            case "war" -> Genre.WAR;
            case "history" -> Genre.HISTORY;
            case "thriller" -> Genre.THRILLER;
            case "mystery" -> Genre.MYSTERY;
            case "family" -> Genre.FAMILY;
            case "horror" -> Genre.HORROR;
            case "fantasy" -> Genre.FANTASY;
            case "science fiction" -> Genre.SCIENCE_FICTION;
            case "action & adventure" -> Genre.ACTION_ADVENTURE;
            case "sci-fi & fantasy" -> Genre.SCI_FI_FANTASY;
            case "animation" -> Genre.ANIMATION;
            case "kids" -> Genre.KIDS;
            case "western" -> Genre.WESTERN;
            case "tv movie" -> Genre.TV_MOVIE;
            default -> null;
        };
    }

    /**
     * Transforms a string into an enum
     * @param award for actors
     * @return an ActorsAwards Enum
     */
    public static ActorsAwards stringToAwards(final String award) {
        return switch (award) {
            case "BEST_SCREENPLAY" -> ActorsAwards.BEST_SCREENPLAY;
            case "BEST_SUPPORTING_ACTOR" -> ActorsAwards.BEST_SUPPORTING_ACTOR;
            case "BEST_DIRECTOR" -> ActorsAwards.BEST_DIRECTOR;
            case "BEST_PERFORMANCE" -> ActorsAwards.BEST_PERFORMANCE;
            case "PEOPLE_CHOICE_AWARD" -> ActorsAwards.PEOPLE_CHOICE_AWARD;
            default -> null;
        };
    }

    /**
     * Transforms an array of JSON's into an array of strings
     * @param array of JSONs
     * @return a list of strings
     */
    public static ArrayList<String> convertJSONArray(final JSONArray array) {
        if (array != null) {
            ArrayList<String> finalArray = new ArrayList<>();
            for (Object object : array) {
                finalArray.add((String) object);
            }
            return finalArray;
        } else {
            return null;
        }
    }

    /**
     * Transforms an array of JSON's into a map
     * @param jsonActors array of JSONs
     * @return a map with ActorsAwardsa as key and Integer as value
     */
    public static Map<ActorsAwards, Integer> convertAwards(final JSONArray jsonActors) {
        Map<ActorsAwards, Integer> awards = new LinkedHashMap<>();

        for (Object iterator : jsonActors) {
            awards.put(stringToAwards((String) ((JSONObject) iterator).get(Constants.AWARD_TYPE)),
                    Integer.parseInt(((JSONObject) iterator).get(Constants.NUMBER_OF_AWARDS)
                            .toString()));
        }

        return awards;
    }

    /**
     * Transforms an array of JSON's into a map
     * @param movies array of JSONs
     * @return a map with String as key and Integer as value
     */
    public static Map<String, Integer> watchedMovie(final JSONArray movies) {
        Map<String, Integer> mapVideos = new LinkedHashMap<>();

        if (movies != null) {
            for (Object movie : movies) {
                mapVideos.put((String) ((JSONObject) movie).get(Constants.NAME),
                        Integer.parseInt(((JSONObject) movie).get(Constants.NUMBER_VIEWS)
                                .toString()));
            }
        } else {
            System.out.println("NU ESTE VIZIONAT NICIUN FILM");
        }

        return mapVideos;
    }

    /**
     * Initialize the Users Database
     * @param input - object containing information about the input
     * @return an array of User
     */
    public static ArrayList<User> initUsersDatabase(final Input input) {
        ArrayList<User> users = new ArrayList<User>();
        for (UserInputData u : input.getUsers()) {
            users.add(new User(u));
        }
        return users;
    }

    /**
     * Initialize the Actors Database
     * @param input - object containing information about the input
     * @return an array of Actor
     */
    public static ArrayList<Actor> initActorsDatabase(final Input input) {
        ArrayList<Actor> actors = new ArrayList<Actor>();
        for (ActorInputData a : input.getActors()) {
            actors.add(new Actor(a));
        }
        return actors;
    }

    /**
     * Initialize the Movies Database
     * @param input - object containing information about the input
     * @return an array of Movies
     */
    public static ArrayList<Movie> initMoviesDatabase(final Input input) {
        ArrayList<Movie> movies = new ArrayList<Movie>();
        for (MovieInputData m : input.getMovies()) {
            int noOfViews = 0;
            for (UserInputData u : input.getUsers()) {
                if (u.getHistory().containsKey(m.getTitle())) {
                    noOfViews += u.getHistory().get(m.getTitle());
                }
            }
            movies.add(new Movie(m, noOfViews));
        }
        return movies;
    }

    /**
     * Initialize the Serials Database
     * @param input - object containing information about the input
     * @return an array of Serials
     */
    public static ArrayList<Serial> initSerialDatabase(final Input input) {
        ArrayList<Serial> serials = new ArrayList<Serial>();
        for (SerialInputData s : input.getSerials()) {
            int noOfViews = 0;
            for (UserInputData u : input.getUsers()) {
                if (u.getHistory().containsKey(s.getTitle())) {
                    noOfViews += u.getHistory().get(s.getTitle());
                }
            }
            serials.add(new Serial(s, noOfViews));
        }
        return serials;
    }

    /**
     * Obtain the reference to the User specified by username
     * @param users database
     * @param username of the User who we are looking for
     * @return an User object
     */
    public static User getUserRef(final ArrayList<User> users, final String username) {
        for (User u : users) {
            if (u.getData().getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Obtain the reference to the Movie specified by title
     * @param movies database
     * @param title of the Movie which we are looking for
     * @return a Movie object
     */
    public static Movie getMovieRef(final ArrayList<Movie> movies, final String title) {
        for (Movie m : movies) {
            if (m.getData().getTitle().equalsIgnoreCase(title)) {
                return m;
            }
        }
        return null;
    }

    /**
     * Obtain the reference to the Serial specified by title
     * @param serials database
     * @param title of the Serial which we are looking for
     * @return a Serial object
     */
    public static Serial getSerialRef(final ArrayList<Serial> serials, final String title) {
        for (Serial s : serials) {
            if (s.getData().getTitle().equalsIgnoreCase(title)) {
                return s;
            }
        }
        return null;
    }

    /**
     *
     * @param input - object containing information about the input
     * @param title of the serial which we are looking for
     * @param currentSeason - the number of the Season to be returned
     * @return a reference to a Season
     */
    public static Season getSeasonToBeRated(final Input input,
                                            final String title, final int currentSeason) {
        Season season = null;
        for (SerialInputData s : input.getSerials()) {
            if (s.getTitle().equalsIgnoreCase(title)) {
                season = s.getSeasons().get(currentSeason - 1);
                break;
            }
        }
        return season;
    }

    /**
     * Method to determine whether a video is a Movie or not
     * @param input - object containing information about the input
     * @param title of the video
     * @return true if the video is a Movie
     */
    public static boolean isMovie(final Input input, final String title) {
        for (MovieInputData m : input.getMovies()) {
            if (m.getTitle().equalsIgnoreCase(title)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Method to check if an Actor has all the awards requested in the query
     * @param actor on which the method to be applied
     * @param awards list
     * @return true if the Actor has all the awards in the list, false otherwise
     */
    public static boolean hasAllAwards(final Actor actor, final List<String> awards) {
        for (String a : awards) {
            if (!actor.getData().getAwards().containsKey(ActorsAwards.valueOf(a))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Method to check if an Actor description has all the keywords requested
     * @param actor on which the method to be applied
     * @param words list
     * @return true if the Actor has all the keywords requested, false otherwise
     */
    public static boolean hasAllWords(final Actor actor, final List<String> words) {
        String desc = actor.getData().getCareerDescription().toLowerCase();

        for (String a : words) {
            if (!desc.contains(" " + a.toLowerCase() + " ")
                    && !desc.contains("-" + a.toLowerCase() + " ")
                    && !desc.contains(" " + a.toLowerCase() + "-")
                    && !desc.contains("-" + a.toLowerCase() + ".")
                    && !desc.contains("-" + a.toLowerCase() + ",")
                    && !desc.contains(" " + a.toLowerCase() + ".")
                    && !desc.contains(" " + a.toLowerCase() + ",")) {
                return false;
            }
        }
        return true;
    }

    /**
     * Method to check if a Movie has all the filters requested in the query
     * @param movie on which the method to be applied
     * @param filters List of Lists
     * @return true if the Movie has all the filters, false otherwise
     */
    public static boolean hasAllFiltersMovie(final Movie movie, final List<List<String>> filters) {
        // Year
        if (filters.get(Constants.YEAR_IDX).get(0) != null) {
            String yearString = String.valueOf(movie.getData().getYear());
            for (String s : filters.get(Constants.YEAR_IDX)) {
                if (!yearString.equalsIgnoreCase(s)) {
                    return false;
                }
            }
        }
        // Genre
        if (filters.get(Constants.GENRE_IDX).get(0) != null) {
            for (String s : filters.get(Constants.GENRE_IDX)) {
                if (!movie.getData().getGenres().contains(s)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Method to check if a Serial has all the filters requested in the query
     * @param serial on which the method to be applied
     * @param filters List of Lists
     * @return true if the Serial has all the filters, false otherwise
     */
    public static boolean hasAllFiltersSerial(final Serial serial,
                                              final List<List<String>> filters) {
        // Year
        if (filters.get(Constants.YEAR_IDX).get(0) != null) {
            String yearString = String.valueOf(serial.getData().getYear());
            for (String s : filters.get(Constants.YEAR_IDX)) {
                if (!yearString.equalsIgnoreCase(s)) {
                    return false;
                }
            }
        }

        // Genre
        if (filters.get(Constants.GENRE_IDX).get(0) != null) {
            for (String s : filters.get(Constants.GENRE_IDX)) {
                if (!serial.getData().getGenres().contains(s)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Method to sort a Map with Integer key according to the query criteria
     * @param unsortedMap - the map to be sorted
     * @param sortType ascending or descending
     * @return a sorted ArrayList
     */
    public static ArrayList<Map.Entry<String, Integer>> sortIMap(final Map<String,
                                        Integer> unsortedMap, final String sortType) {

        ArrayList<Map.Entry<String, Integer>> list = new ArrayList<>(unsortedMap.entrySet());
        list.sort(new Comparator<>() {
            @Override
            public int compare(final Map.Entry<String, Integer> o1,
                               final Map.Entry<String, Integer> o2) {
                if (o1.getValue().equals(o2.getValue())) {
                    if (sortType.equalsIgnoreCase(Constants.ASCENDING)) {
                        return o1.getKey().compareTo(o2.getKey());
                    }
                    return o2.getKey().compareTo(o1.getKey());
                } else {
                    if (sortType.equalsIgnoreCase(Constants.ASCENDING)) {
                        return o1.getValue().compareTo(o2.getValue());
                    }
                    return o2.getValue().compareTo(o1.getValue());
                }
            }
        });

        return list;
    }

    /**
     * Method to sort a Map with Double key according to the query criteria
     * @param unsortedMap - the map to be sorted
     * @param sortType ascending or descending
     * @return a sorted ArrayList
     */
    public static ArrayList<Map.Entry<String, Double>> sortDMap(final Map<String,
            Double> unsortedMap, final String sortType) {

        ArrayList<Map.Entry<String, Double>> list = new ArrayList<>(unsortedMap.entrySet());
        list.sort(new Comparator<>() {
            @Override
            public int compare(final Map.Entry<String, Double> o1,
                               final Map.Entry<String, Double> o2) {
                if (o1.getValue().equals(o2.getValue())) {
                    if (sortType.equalsIgnoreCase(Constants.ASCENDING)) {
                        return o1.getKey().compareTo(o2.getKey());
                    }
                    return o2.getKey().compareTo(o1.getKey());
                } else {
                    if (sortType.equalsIgnoreCase(Constants.ASCENDING)) {
                        return o1.getValue().compareTo(o2.getValue());
                    }
                    return o2.getValue().compareTo(o1.getValue());
                }
            }
        });

        return list;
    }

    /**
     * Get the first unseen video from the Databse
     * @param fileWriter writer
     * @param id of the action
     * @param movies list from the Database
     * @param serials list from the Database
     * @param user on which the recommendation to be applied
     * @param type of the Recommendation
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public static JSONObject firstFromDatabase(final Writer fileWriter, final int id,
                                               final ArrayList<Movie> movies,
                                               final ArrayList<Serial> serials,
                                               final User user, final String type)
                                               throws IOException {
        for (Movie m : movies) {
            if (!user.getData().getHistory().containsKey(m.getData().getTitle())) {
                return fileWriter.writeFile(id, "", type + "Recommendation result: "
                        + m.getData().getTitle());
            }
        }
        for (Serial s : serials) {
            if (!user.getData().getHistory().containsKey(s.getData().getTitle())) {
                return fileWriter.writeFile(id, "",  type + "Recommendation result: "
                        + s.getData().getTitle());
            }
        }
        return fileWriter.writeFile(id, "",  type + "Recommendation cannot be applied!");
    }
}
