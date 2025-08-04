package solver.actions;

import actor.ActorsAwards;
import fileio.ActorInputData;
import solver.video.Movie;
import solver.video.Serial;
import utils.Utils;

import java.util.ArrayList;
import java.util.Map;

public class Actor {
    /**
     * Information about an actor, retrieved from parsing the input test files
     */
    private final ActorInputData data;
    /**
     * The filmography rating for this Actor
     */
    private Double filmographyRating;
    /**
     * The number of awards this Actor has
     */
    private int numberOfAwards;

    public Actor(final ActorInputData data) {
        this.data = data;
        this.filmographyRating = 0.0;

        /*
        Compute the number of awards for this User
         */
        if (data.getAwards() != null) {
            for (Map.Entry<ActorsAwards, Integer> entry : data.getAwards().entrySet()) {
                this.numberOfAwards += entry.getValue();
            }
        } else {
            this.numberOfAwards = 0;
        }

    }

    /**
     * Calculate the filmography rating of this Actor
     * @param movies list from the Database
     * @param serials list from the Database
     */
    public void computeFilmographyRating(final ArrayList<Movie> movies,
                                         final ArrayList<Serial> serials) {
        Double rating = 0.0;
        int count = 0;
        Movie movie;
        Serial serial;
        for (String videoTitle : data.getFilmography()) {
            movie = Utils.getMovieRef(movies, videoTitle);
            if (movie != null && movie.getRating() > 0.0) {
                    rating += movie.getRating();
                    count++;
            } else {
                serial = Utils.getSerialRef(serials, videoTitle);
                if (serial != null && serial.getRating() > 0.0) {
                    rating += serial.getRating();
                    count++;
                }
            }
        }
        if (count > 0) {
            this.filmographyRating = rating / count;
        }
    }

    /** Get data about this Actor */
    public ActorInputData getData() {
        return data;
    }

    /** Get the filmography rating of this Actor */
    public Double getFilmographyRating() {
        return filmographyRating;
    }

    /** Get the number of awards won by this Actor */
    public int getNumberOfAwards() {
        return numberOfAwards;
    }
}
