package beans;

// This bean handles all movie review data and database operations
// It is used by JSF pages to save, display, edit and delete reviews

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import javax.sql.DataSource;

// This makes the bean accessible in JSF pages using #{movieReviewBean}
@Named("movieReviewBean")

// This keeps the bean alive during the user session
@SessionScoped
public class MovieReviewBean implements Serializable {

    // Variables that match database columns
    private int reviewId;
    private String movieTitle;
    private String reviewerName;
    private String genre;
    private int rating;
    private String reviewText;
    private String reviewDate;

    // This connects to the database resource configured in GlassFish
    @Resource(lookup = "jdbc/moviereviewsdb")
    private DataSource dataSource;

    // Default constructor
    public MovieReviewBean() {
    }

    // ===== GETTERS AND SETTERS =====

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
        this.reviewDate = reviewDate;
    }

    // ===== SAVE NEW REVIEW =====
    // This method inserts a new review into the database
    public String save() throws SQLException {

        // Check if datasource exists
        if (dataSource == null) {
            throw new SQLException("Unable to obtain DataSource");
        }

        // Open connection
        Connection connection = dataSource.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to DataSource");
        }

        try {
            // SQL insert query
            PreparedStatement addReview = connection.prepareStatement(
                "INSERT INTO MOVIE_REVIEWS " +
                "(MOVIE_TITLE, REVIEWER_NAME, GENRE, RATING, REVIEW_TEXT, REVIEW_DATE) " +
                "VALUES (?, ?, ?, ?, ?, ?)"
            );

            // Set values from form
            addReview.setString(1, getMovieTitle());
            addReview.setString(2, getReviewerName());
            addReview.setString(3, getGenre());
            addReview.setInt(4, getRating());
            addReview.setString(5, getReviewText());
            addReview.setString(6, getReviewDate());

            // Execute query
            addReview.executeUpdate();

            // Clear form after saving
            clearForm();

            // Redirect to reviews page
            return "reviews.xhtml?faces-redirect=true";

        } finally {
            connection.close();
        }
    }

    // ===== GET ALL REVIEWS =====
    // This method retrieves all reviews from the database
    public List<MovieReviewBean> getReviews() throws SQLException {

        List<MovieReviewBean> reviews = new ArrayList<>();

        if (dataSource == null) {
            throw new SQLException("Unable to obtain DataSource");
        }

        Connection connection = dataSource.getConnection();

        if (connection == null) {
            throw new SQLException("Unable to connect to DataSource");
        }

        try {
            // SQL select query
            PreparedStatement getReviews = connection.prepareStatement(
                "SELECT * FROM MOVIE_REVIEWS ORDER BY REVIEW_ID"
            );

            ResultSet resultSet = getReviews.executeQuery();

            // Loop through results
            while (resultSet.next()) {

                MovieReviewBean review = new MovieReviewBean();

                review.setReviewId(resultSet.getInt("REVIEW_ID"));
                review.setMovieTitle(resultSet.getString("MOVIE_TITLE"));
                review.setReviewerName(resultSet.getString("REVIEWER_NAME"));
                review.setGenre(resultSet.getString("GENRE"));
                review.setRating(resultSet.getInt("RATING"));
                review.setReviewText(resultSet.getString("REVIEW_TEXT"));
                review.setReviewDate(resultSet.getString("REVIEW_DATE"));

                reviews.add(review);
            }

            return reviews;

        } finally {
            connection.close();
        }
    }

    // ===== DELETE REVIEW =====
    // Deletes a review using its ID
    public String delete(int id) throws SQLException {

        Connection connection = dataSource.getConnection();

        try {
            PreparedStatement deleteReview = connection.prepareStatement(
                "DELETE FROM MOVIE_REVIEWS WHERE REVIEW_ID = ?"
            );

            deleteReview.setInt(1, id);
            deleteReview.executeUpdate();

            return "reviews.xhtml?faces-redirect=true";

        } finally {
            connection.close();
        }
    }

    // ===== LOAD REVIEW FOR EDIT =====
    // Loads selected review into the form
    public String loadReview(int id) throws SQLException {

        Connection connection = dataSource.getConnection();

        try {
            PreparedStatement getReview = connection.prepareStatement(
                "SELECT * FROM MOVIE_REVIEWS WHERE REVIEW_ID = ?"
            );

            getReview.setInt(1, id);

            ResultSet resultSet = getReview.executeQuery();

            if (resultSet.next()) {
                setReviewId(resultSet.getInt("REVIEW_ID"));
                setMovieTitle(resultSet.getString("MOVIE_TITLE"));
                setReviewerName(resultSet.getString("REVIEWER_NAME"));
                setGenre(resultSet.getString("GENRE"));
                setRating(resultSet.getInt("RATING"));
                setReviewText(resultSet.getString("REVIEW_TEXT"));
                setReviewDate(resultSet.getString("REVIEW_DATE"));
            }

            return "editreview.xhtml?faces-redirect=true";

        } finally {
            connection.close();
        }
    }

    // ===== UPDATE REVIEW =====
    // Updates an existing review
    public String update() throws SQLException {

        Connection connection = dataSource.getConnection();

        try {
            PreparedStatement updateReview = connection.prepareStatement(
                "UPDATE MOVIE_REVIEWS SET " +
                "MOVIE_TITLE=?, REVIEWER_NAME=?, GENRE=?, RATING=?, REVIEW_TEXT=?, REVIEW_DATE=? " +
                "WHERE REVIEW_ID=?"
            );

            updateReview.setString(1, getMovieTitle());
            updateReview.setString(2, getReviewerName());
            updateReview.setString(3, getGenre());
            updateReview.setInt(4, getRating());
            updateReview.setString(5, getReviewText());
            updateReview.setString(6, getReviewDate());
            updateReview.setInt(7, getReviewId());

            updateReview.executeUpdate();

            clearForm();

            return "reviews.xhtml?faces-redirect=true";

        } finally {
            connection.close();
        }
    }

    // ===== CLEAR FORM =====
    // Resets all form fields
    public void clearForm() {
        reviewId = 0;
        movieTitle = "";
        reviewerName = "";
        genre = "";
        rating = 0;
        reviewText = "";
        reviewDate = "";
    }
}