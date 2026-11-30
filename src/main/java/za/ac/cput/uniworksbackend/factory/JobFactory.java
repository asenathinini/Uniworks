package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Category;
import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.util.Helper;

import java.math.BigDecimal;
import java.time.LocalDate;

public class JobFactory {

    public static Job createJob(
            Client client,
            Category category,
            String jobTitle,
            String summary,
            String description,
            String responsibilities,
            BigDecimal budget,
            Job.PaymentType paymentType,
            Integer durationValue,
            Job.DurationUnit durationUnit,
            Job.WorkMode workMode,
            String location,
            LocalDate deadline,
            Job.JobStatus status) {

        if (client == null) {
            return null;
        }

        if (category == null) {
            return null;
        }

        if (Helper.isNullOrEmpty(jobTitle)) {
            return null;
        }

        if (Helper.isNullOrEmpty(description)) {
            return null;
        }

        if (budget == null || budget.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (paymentType == null) {
            return null;
        }

        if (workMode == null) {
            return null;
        }

        if (deadline == null) {
            return null;
        }

        if (status == null) {
            return null;
        }

        return new Job.Builder()
                .setClient(client)
                .setCategory(category)
                .setJobTitle(jobTitle)
                .setSummary(summary)
                .setDescription(description)
                .setResponsibilities(responsibilities)
                .setBudget(budget)
                .setPaymentType(paymentType)
                .setDurationValue(durationValue)
                .setDurationUnit(durationUnit)
                .setWorkMode(workMode)
                .setLocation(location)
                .setDeadline(deadline)
                .setStatus(status)
                .build();
    }
}