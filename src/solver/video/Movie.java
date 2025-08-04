package solver.video;

import fileio.MovieInputData;

public class Movie {
    /**
     * Information about a movie, retrieved from parsing the input test files
     */
    private final MovieInputData data;
    /**
     * The number of views of this Movie
     */
    private int noOfViews;
    /**
     * The number of ratings given for this Movie
     */
    private int noOfRatings;
    /**
     * The sum of ratings given for this Movie
     * (useful for computing the rating of this movie)
     */
    private Double ratingsSum;
    /**
     * The rating of this movie
     */
    private Double rating;

    public Movie(final MovieInputData data, final int noOfViews) {
        this.data = data;
        this.noOfViews = noOfViews;
        this.noOfRatings = 0;
        this.ratingsSum = 0.0;
        this.rating = 0.0;
    }

    /** Increment the views if a User has viewed this Movie */
    public void incrementViews() {
        this.noOfViews++;
    }

    /** Useful for computing this Movie rating */
    public void incrementNoOfRatings() {
        this.noOfRatings++;
    }

    /** Useful for computing this Movie rating */
    public void addGrade(final Double grade) {
        this.ratingsSum += grade;
    }

    /** Update the rating of this Movie */
    public void updateRating() {
        this.rating = this.ratingsSum / this.noOfRatings;
    }

    /** Get data about this Movie */
    public MovieInputData getData() {
        return data;
    }

    /** How many times this Movie has been seen */
    public int getNoOfViews() {
        return noOfViews;
    }

    /** Get this Movie rating */
    public Double getRating() {
        return rating;
    }
}
