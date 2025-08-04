package solver.actions;

import solver.video.Movie;
import solver.video.Serial;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public final class GenrePopularity {
    /**
     * A map containing all genres and the computed popularity for
     * each of them
     */
    private final Map<String, Integer> genrePopularity;

    public GenrePopularity() {
        genrePopularity = new HashMap<String, Integer>();
        genrePopularity.put("action", 0);
        genrePopularity.put("adventure", 0);
        genrePopularity.put("drama", 0);
        genrePopularity.put("comedy", 0);
        genrePopularity.put("crime", 0);
        genrePopularity.put("romance", 0);
        genrePopularity.put("war", 0);
        genrePopularity.put("history", 0);
        genrePopularity.put("thriller", 0);
        genrePopularity.put("mystery", 0);
        genrePopularity.put("family", 0);
        genrePopularity.put("horror", 0);
        genrePopularity.put("fantasy", 0);
        genrePopularity.put("science fiction", 0);
        genrePopularity.put("action & adventure", 0);
        genrePopularity.put("sci-fi & fantasy", 0);
        genrePopularity.put("animation", 0);
        genrePopularity.put("kids", 0);
        genrePopularity.put("western", 0);
        genrePopularity.put("tv movie", 0);
    }

    /**
     * Sort the genrePopularity map
     * @param movies list from the Database
     * @param serials list from the Database
     * @return a sorted ArrayList
     */
    public ArrayList<Map.Entry<String, Integer>> getSortedGenreList(
                                                 final ArrayList<Movie> movies,
                                                 final ArrayList<Serial> serials) {
        for (Movie m : movies) {
            for (String genre : m.getData().getGenres()) {
                genrePopularity.put(genre.toLowerCase(),
                        genrePopularity.get(genre.toLowerCase()) + m.getNoOfViews());
            }
        }
        for (Serial s : serials) {
            for (String genre : s.getData().getGenres()) {
                genrePopularity.put(genre.toLowerCase(),
                        genrePopularity.get(genre.toLowerCase()) + s.getNoOfViews());
            }
        }

        ArrayList<Map.Entry<String, Integer>> list = new ArrayList<>(genrePopularity.entrySet());
        list.sort(new Comparator<>() {
            @Override
            public int compare(final Map.Entry<String, Integer> o1,
                               final Map.Entry<String, Integer> o2) {
                    return o2.getValue().compareTo(o1.getValue());
            }
        });
        return list;
    }
}
