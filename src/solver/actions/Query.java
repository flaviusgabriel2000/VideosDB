package solver.actions;

import common.Constants;
import entertainment.Season;
import fileio.Writer;
import org.json.simple.JSONObject;
import solver.video.Movie;
import solver.video.Serial;
import solver.User;
import utils.Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class Query {
    /**
     * Users list from the Database
     */
    private final ArrayList<User> users;
    /**
     * Actors list from the Database
     */
    private final ArrayList<Actor> actors;
    /**
     * Movies list from the Database
     */
    private final ArrayList<Movie> movies;
    /**
     * Serials list from the Database
     */
    private final ArrayList<Serial> serials;

    public Query(final ArrayList<User> users, final ArrayList<Actor> actors,
                 final ArrayList<Movie> movies, final ArrayList<Serial> serials) {
        this.users = users;
        this.actors = actors;
        this.movies = movies;
        this.serials = serials;
    }

    /**
     * Get the first N actors sorted by their filmography rating
     * @param fileWriter writer
     * @param id of the action
     * @param number - the query limit
     * @param sortType of this query
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject actorsAverage(final Writer fileWriter, final int id,
                                    final int number, final String sortType) throws IOException {
        Map<String, Double> unsortedMap = new HashMap<String, Double>();
        for (Actor a : actors) {
            a.computeFilmographyRating(movies, serials);
            if (a.getFilmographyRating() > 0.0) {
                unsortedMap.put(a.getData().getName(), a.getFilmographyRating());
            }
        }
        ArrayList<Map.Entry<String, Double>> sortedList = Utils.sortDMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Double> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * All actors having all the awards specified in the query
     * @param fileWriter writer
     * @param id of the action
     * @param awards list
     * @param sortType of this query
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject actorsAwards(final Writer fileWriter,
                                   final int id, final List<String> awards,
                                   final String sortType) throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        for (Actor a : actors) {
            if (Utils.hasAllAwards(a, awards)) {
                unsortedMap.put(a.getData().getName(), a.getNumberOfAwards());
            }
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = Utils.sortIMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            for (Map.Entry<String, Integer> entry : sortedList) {
                stringBuilder.append(entry.getKey() + ", ");
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * All the actors having all the keywords specified in the query
     * in their description
     * @param fileWriter writer
     * @param id of the action
     * @param words List
     * @param sortType of this query
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject actorsFilterDescription(final Writer fileWriter,
                                              final int id, final List<String> words,
                                              final String sortType)  throws IOException {
        ArrayList<String> actorsList = new ArrayList<String>();
        for (Actor a : actors) {
            if (Utils.hasAllWords(a, words)) {
                actorsList.add(a.getData().getName());
            }
        }
        actorsList.sort(new Comparator<>() {
            @Override
            public int compare(final String o1, final String o2) {
                if (sortType.equalsIgnoreCase(Constants.ASCENDING)) {
                    return o1.compareTo(o2);
                }
                return o2.compareTo(o1);
            }
        });
        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!actorsList.isEmpty()) {
            notEmpty = 1;
            for (String s : actorsList) {
                stringBuilder.append(s + ", ");
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * Gets first N videos sorted by rating which have the all the filters specified
     * @param fileWriter writer
     * @param objectType movie/serial
     * @param id of the action
     * @param filters List of Lists
     * @param sortType ascending or descending
     * @param number - the query limit
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject videosRating(final Writer fileWriter, final String objectType,
                                   final int id, final List<List<String>> filters,
                                   final String sortType, final int number)  throws IOException {
        Map<String, Double> unsortedMap = new HashMap<String, Double>();
        if (objectType.equalsIgnoreCase(Constants.MOVIES)) {
            for (Movie m : movies) {
                if (Utils.hasAllFiltersMovie(m, filters) && m.getRating() > 0.0) {
                    unsortedMap.put(m.getData().getTitle(), m.getRating());
                }
            }
        } else {
            for (Serial s : serials) {
                if (Utils.hasAllFiltersSerial(s, filters) && s.getRating() > 0.0) {
                    unsortedMap.put(s.getData().getTitle(), s.getRating());
                }
            }
        }
        ArrayList<Map.Entry<String, Double>> sortedList = Utils.sortDMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Double> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * Gets first N videos sorted by no. of favorites which have the all the filters specified
     * @param fileWriter writer
     * @param objectType movie/serial
     * @param id of the action
     * @param filters List of Lists
     * @param sortType ascending or descending
     * @param number - the query limit
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject videosFavorite(final Writer fileWriter, final String objectType,
                                     final int id, final List<List<String>> filters,
                                     final String sortType, final int number)  throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        if (objectType.equalsIgnoreCase(Constants.MOVIES)) {
            for (Movie m : movies) {
                if (Utils.hasAllFiltersMovie(m, filters)) {
                    int appearances = 0;
                    for (User u : users) {
                        if (u.getData().getFavoriteMovies().contains(m.getData().getTitle())) {
                            appearances++;
                        }
                    }
                    if (appearances > 0) {
                        unsortedMap.put(m.getData().getTitle(), appearances);
                    }
                }
            }
        } else {
            for (Serial s : serials) {
                if (Utils.hasAllFiltersSerial(s, filters)) {
                    int appearances = 0;
                    for (User u : users) {
                        if (u.getData().getFavoriteMovies().contains(s.getData().getTitle())) {
                            appearances++;
                        }
                    }
                    if (appearances > 0) {
                        unsortedMap.put(s.getData().getTitle(), appearances);
                    }
                }
            }
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = Utils.sortIMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Integer> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * Get first "number" videos sorted by their duration
     * @param fileWriter writer
     * @param objectType movie/serial
     * @param id of the action
     * @param filters List of Lists
     * @param sortType ascending or descending
     * @param number - the query limit
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject videosLongest(final Writer fileWriter, final String objectType,
                                    final int id, final List<List<String>> filters,
                                    final String sortType, final int number)  throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        if (objectType.equalsIgnoreCase(Constants.MOVIES)) {
            for (Movie m : movies) {
                if (Utils.hasAllFiltersMovie(m, filters)) {
                    unsortedMap.put(m.getData().getTitle(), m.getData().getDuration());
                }
            }
        } else {
            for (Serial s : serials) {
                if (Utils.hasAllFiltersSerial(s, filters)) {
                    int duration = 0;
                    for (Season season : s.getData().getSeasons()) {
                        duration += season.getDuration();
                    }
                    unsortedMap.put(s.getData().getTitle(), duration);
                }
            }
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = Utils.sortIMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Integer> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * Get first "number" videos sorted by their noOfViews
     * @param fileWriter writer
     * @param objectType movie/serial
     * @param id of the action
     * @param filters List of Lists
     * @param sortType ascending or descending
     * @param number - the query limit
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject videosMostViewed(final Writer fileWriter, final String objectType,
                                       final int id, final List<List<String>> filters,
                                       final String sortType,
                                       final int number)  throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        if (objectType.equalsIgnoreCase(Constants.MOVIES)) {
            for (Movie m : movies) {
                if (Utils.hasAllFiltersMovie(m, filters) && m.getNoOfViews() > 0) {
                    unsortedMap.put(m.getData().getTitle(), m.getNoOfViews());
                }
            }
        } else {
            for (Serial s : serials) {
                if (Utils.hasAllFiltersSerial(s, filters) && s.getNoOfViews() > 0) {
                    unsortedMap.put(s.getData().getTitle(), s.getNoOfViews());
                }
            }
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = Utils.sortIMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Integer> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }

    /**
     * Get first "number" most active Users
     * @param fileWriter writer
     * @param id of the action
     * @param sortType ascending or descending
     * @param number - the query limit
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject usersNoOfRatings(final Writer fileWriter,
                                       final int id, final String sortType,
                                       final int number)  throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        for (User u : users) {
            if (u.getNoOfRatings() > 0) {
                unsortedMap.put(u.getData().getUsername(), u.getNoOfRatings());
            }
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = Utils.sortIMap(unsortedMap, sortType);

        StringBuilder stringBuilder = new StringBuilder("Query result: [");
        int notEmpty = 0;
        if (!sortedList.isEmpty()) {
            notEmpty = 1;
            int i = 1;
            for (Map.Entry<String, Integer> entry : sortedList) {
                if (i <= number) {
                    stringBuilder.append(entry.getKey() + ", ");
                    i++;
                }
            }
        }
        String queryResult = stringBuilder.toString();
        if (notEmpty == 1) {
            queryResult = queryResult.replaceAll(".$", "");
            queryResult = queryResult.replaceAll(".$", "");
        }
        return fileWriter.writeFile(id, "", queryResult + "]");
    }
}
