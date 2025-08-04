package solver.video;

import entertainment.Season;
import fileio.SerialInputData;

import java.util.ArrayList;

public class Serial {
    /**
     * Information about a tv show, retrieved from parsing the input test files
     */
    private final SerialInputData data;
    /**
     * The number of views of this Serial
     */
    private int noOfViews;
    /**
     * The rating of this Serial
     */
    private Double rating;

    public Serial(final SerialInputData data, final int noOfViews) {
        this.data = data;
        this.noOfViews = noOfViews;
        this.rating = 0.0;
    }

    /** Increment the views if an User has viewed this Serial */
    public void incrementViews() {
        this.noOfViews++;
    }

    /** Update the rating of this Serial */
    public void updateRating() {
        ArrayList<Double> seasonAverages = new ArrayList<Double>();
        Double seasonSum;
        Double serialSum = 0.0;
        for (Season s : this.data.getSeasons()) {
            if (!s.getRatings().isEmpty()) {
                seasonSum = 0.0;
                for (Double d : s.getRatings()) {
                    seasonSum += d;
                }
                seasonAverages.add(seasonSum / s.getRatings().size());
            }
        }
        for (Double d : seasonAverages) {
            serialSum += d;
        }

        this.rating = serialSum / this.data.getSeasons().size();
    }

    /** Get data about this Serial */
    public SerialInputData getData() {
        return data;
    }

    /** How many times this Serial has been seen */
    public int getNoOfViews() {
        return noOfViews;
    }

    /** Get this Serial rating */
    public Double getRating() {
        return rating;
    }
}
