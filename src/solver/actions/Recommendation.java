package solver.actions;

import common.Constants;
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
import java.util.Map;
import java.util.stream.Collectors;

public class Recommendation {
    /**
     * Users list from the Database
     */
    private final ArrayList<User> users;
    /**
     * Movies list from the Database
     */
    private final ArrayList<Movie> movies;
    /**
     * Serials list from the Database
     */
    private final ArrayList<Serial> serials;

    public Recommendation(final ArrayList<User> users, final ArrayList<Movie> movies,
                          final ArrayList<Serial> serials) {
        this.users = users;
        this.movies = movies;
        this.serials = serials;
    }

    /**
     * Gets the first unseen video by an User from the Database
     * @param fileWriter writer
     * @param id of the action
     * @param user on which the recommendation to be applied
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject standardRec(final Writer fileWriter, final int id,
                                  final User user) throws IOException {
        for (Movie m : movies) {
            if (!user.getData().getHistory().containsKey(m.getData().getTitle())) {
                return fileWriter.writeFile(id, "", "StandardRecommendation result: "
                + m.getData().getTitle());
            }
        }
        for (Serial s : serials) {
            if (!user.getData().getHistory().containsKey(s.getData().getTitle())) {
                return fileWriter.writeFile(id, "", "StandardRecommendation result: "
                        + s.getData().getTitle());
            }
        }
        return fileWriter.writeFile(id, "", "StandardRecommendation cannot be applied!");
    }

    /**
     * Gets the first unseen video by an User from the Database
     * @param fileWriter writer
     * @param id of the action
     * @param user on which the recommendation to be applied
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject bestUnseenRec(final Writer fileWriter, final int id,
                                  final User user) throws IOException {
        Map<String, Double> unsortedMap = new HashMap<String, Double>();
        for (Movie m : movies) {
            if (!user.getData().getHistory().containsKey(m.getData().getTitle())
                    && m.getRating() > 0.0) {
                unsortedMap.put(m.getData().getTitle(), m.getRating());
            }
        }
        for (Serial s : serials) {
            if (!user.getData().getHistory().containsKey(s.getData().getTitle())
                    && s.getRating() > 0.0) {
                unsortedMap.put(s.getData().getTitle(), s.getRating());
            }
        }
        if (unsortedMap.isEmpty()) {
            return Utils.firstFromDatabase(fileWriter, id,
                    movies, serials, user, "BestRatedUnseen");
        } else {
            ArrayList<Map.Entry<String, Double>> sortedList = Utils.sortDMap(unsortedMap, "desc");
            return fileWriter.writeFile(id, "", "BestRatedUnseenRecommendation result: "
                + sortedList.get(0).getKey());
        }
    }

    /**
     * Get the most popular video unseen by an User
     * @param fileWriter writer
     * @param id of the action
     * @param user on which the recommendation to be applied
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject popularRec(final Writer fileWriter, final int id,
                                 final User user) throws IOException {
        if (!user.getData().getSubscriptionType().equalsIgnoreCase(Constants.PREMIUM)) {
            return fileWriter.writeFile(id, "", "PopularRecommendation cannot be applied!");
        }

        GenrePopularity genrePopularity = new GenrePopularity();
        ArrayList<Map.Entry<String, Integer>> genreList
                = genrePopularity.getSortedGenreList(movies, serials);

        for (Map.Entry<String, Integer> entry : genreList) {
            for (Movie m : movies) {
                if (m.getData().getGenres().stream().map(String::toLowerCase)
                        .collect(Collectors.toList()).contains(entry.getKey())
                        && !user.getData().getHistory().containsKey(m.getData().getTitle())) {
                    return fileWriter.writeFile(id, "", "PopularRecommendation result: "
                        + m.getData().getTitle());
                }
            }
            for (Serial s : serials) {
                if (s.getData().getGenres().stream().map(String::toLowerCase)
                        .collect(Collectors.toList()).contains(entry.getKey())
                        && !user.getData().getHistory().containsKey(s.getData().getTitle())) {
                    return fileWriter.writeFile(id, "", "PopularRecommendation result: "
                            + s.getData().getTitle());
                }
            }
        }
        return fileWriter.writeFile(id, "", "PopularRecommendation cannot be applied!");
    }

    /**
     * Get the most frequent favorite movie from the Database
     * @param fileWriter writer
     * @param id of the action
     * @param user on which the recommendation to be applied
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject favoriteRec(final Writer fileWriter, final int id,
                                  final User user) throws IOException {
        Map<String, Integer> unsortedMap = new HashMap<String, Integer>();
        for (User u : users) {
            for (String favMovie : u.getData().getFavoriteMovies()) {
                if (!unsortedMap.containsKey(favMovie)
                        && !user.getData().getHistory().containsKey(favMovie)) {
                    unsortedMap.put(favMovie, 1);
                } else if (unsortedMap.containsKey(favMovie)) {
                    unsortedMap.put(favMovie, unsortedMap.get(favMovie) + 1);
                }
            }
        }
        if (unsortedMap.isEmpty()) {
            return fileWriter.writeFile(id, "", "FavoriteRecommendation cannot be applied!");
        }
        ArrayList<Map.Entry<String, Integer>> sortedList = new ArrayList<>(unsortedMap.entrySet());
        sortedList.sort(new Comparator<>() {
            @Override
            public int compare(final Map.Entry<String, Integer> o1,
                               final Map.Entry<String, Integer> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });
        return fileWriter.writeFile(id, "", "FavoriteRecommendation result: "
            + sortedList.get(0).getKey());
    }

    /**
     * Get all unseen videos by an User filtered by genre
     * @param fileWriter writer
     * @param id of the action
     * @param user on which the recommendation to be applied
     * @param genre of the video
     * @return a JSON object
     * @throws IOException in case of exceptions to reading / writing
     */
    public JSONObject searchRec(final Writer fileWriter, final int id,
                                final User user, final String genre) throws IOException {
        Map<String, Double> unsortedMap = new HashMap<String, Double>();
        for (Movie m : movies) {
            if (m.getData().getGenres().contains(genre)
                    && !user.getData().getHistory().containsKey(m.getData().getTitle())) {
                unsortedMap.put(m.getData().getTitle(), m.getRating());
            }
        }
        for (Serial s : serials) {
            if (s.getData().getGenres().contains(genre)
                    && !user.getData().getHistory().containsKey(s.getData().getTitle())) {
                unsortedMap.put(s.getData().getTitle(), s.getRating());
            }
        }
        if (unsortedMap.isEmpty()) {
            return fileWriter.writeFile(id, "", "SearchRecommendation cannot be applied!");
        }
        ArrayList<Map.Entry<String, Double>> sortedList = Utils.sortDMap(unsortedMap, "asc");

        StringBuilder stringBuilder = new StringBuilder("SearchRecommendation result: [");
        for (Map.Entry<String, Double> entry : sortedList) {
            stringBuilder.append(entry.getKey() + ", ");
        }
        String queryResult = stringBuilder.toString();
        queryResult = queryResult.replaceAll(".$", "");
        queryResult = queryResult.replaceAll(".$", "");

        return fileWriter.writeFile(id, "", queryResult + "]");
    }

}
