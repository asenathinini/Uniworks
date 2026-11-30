package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.JobAssignment;
import za.ac.cput.uniworksbackend.domain.Review;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.util.Helper;

public class ReviewFactory {

    public static Review createReview(
            JobAssignment assignment,
            User reviewer,
            int rating,
            String comment) {

        if (assignment == null) {
            return null;
        }

        if (reviewer == null) {
            return null;
        }

        if (rating < 1 || rating > 5) {
            return null;
        }

        if (Helper.isNullOrEmpty(comment)) {
            return null;
        }

        return new Review.Builder()
                .setAssignment(assignment)
                .setReviewer(reviewer)
                .setRating(rating)
                .setComment(comment)
                .build();
    }
}