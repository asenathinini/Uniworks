package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Review;
import za.ac.cput.uniworksbackend.repository.ReviewRepository;

import java.util.List;

@Service
public class ReviewService implements IReviewService {

    private final ReviewRepository repository;

    @Autowired
    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    @Override
    public Review create(Review review) {
        return this.repository.save(review);
    }

    @Override
    public Review read(Long reviewId) {
        return this.repository.findById(reviewId).orElse(null);
    }

    @Override
    public Review update(Review review) {
        if (this.repository.existsById(review.getReviewId())) {
            return this.repository.save(review);
        }
        return null;
    }

    @Override
    public boolean delete(Long reviewId) {
        if (this.repository.existsById(reviewId)) {
            this.repository.deleteById(reviewId);
            return true;
        }
        return false;
    }

    @Override
    public List<Review> getAll() {
        return this.repository.findAll();
    }
}
