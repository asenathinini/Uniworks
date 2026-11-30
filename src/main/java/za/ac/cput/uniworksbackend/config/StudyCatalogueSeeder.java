package za.ac.cput.uniworksbackend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.Course;
import za.ac.cput.uniworksbackend.domain.ResidentialArea;
import za.ac.cput.uniworksbackend.domain.StudyField;
import za.ac.cput.uniworksbackend.repository.CourseRepository;
import za.ac.cput.uniworksbackend.repository.ResidentialAreaRepository;
import za.ac.cput.uniworksbackend.repository.StudyFieldRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class StudyCatalogueSeeder implements CommandLineRunner {
    private final StudyFieldRepository fields;
    private final CourseRepository courses;
    private final ResidentialAreaRepository areas;

    public StudyCatalogueSeeder(StudyFieldRepository fields, CourseRepository courses,
                                ResidentialAreaRepository areas) {
        this.fields = fields;
        this.courses = courses;
        this.areas = areas;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, List<String>> catalogue = new LinkedHashMap<>();
        catalogue.put("Applied Sciences", List.of(
                "Bachelor of Food Science and Technology", "Diploma in Nature Conservation",
                "Diploma in Marine Science", "Diploma in Environmental Management",
                "Bachelor in Environmental Health", "Diploma in Horticulture",
                "Diploma in Landscape Architecture", "Diploma in Mathematical Sciences",
                "Diploma in Agriculture", "Diploma in Agricultural Management",
                "Diploma in Biotechnology", "Diploma in Analytical Chemistry",
                "Diploma in Consumer Science: Food and Nutrition"));
        catalogue.put("Business and Management Sciences", List.of(
                "Diploma in Entrepreneurship", "Diploma in Operations Management",
                "Diploma in Management", "Diploma in Marketing", "Diploma in Public Administration",
                "Diploma in Sport and Leisure Management", "Diploma in Tourism",
                "Diploma in Events Management", "Diploma in Hospitality and Hotel Management",
                "Diploma in Hospitality and Food and Beverage Management",
                "Diploma in Hospitality Management and Professional Cookery",
                "Diploma in Real Estate", "Diploma in Retail Business Management",
                "Diploma in Banking", "Bachelor of Paralegal Studies"));
        catalogue.put("Education", List.of(
                "Bachelor of Education in Foundation Phase Teaching",
                "Bachelor of Education in Intermediate Phase Teaching",
                "Bachelor of Education in Senior Phase and FET Teaching",
                "Diploma in Grade R Teaching", "Diploma in Early Childhood Care and Education",
                "Advanced Diploma in Adult and Community Education and Training Teaching",
                "Advanced Diploma in Technical and Vocational Teaching"));
        catalogue.put("Health and Wellness Sciences", List.of(
                "Bachelor of Emergency Medical Care", "Bachelor of Emergency Medical Care (Extended)",
                "Higher Certificate in Emergency Medical Care", "Higher Certificate in Dental Assisting",
                "Bachelor of Health Sciences in Dental Technology",
                "Bachelor of Health Sciences in Medical Laboratory Sciences",
                "Bachelor of Health Sciences in Opticianry",
                "BSc in Medical Imaging and Therapeutic Sciences: Diagnostic Radiography",
                "BSc in Medical Imaging and Therapeutic Sciences: Radiation Therapy",
                "BSc in Medical Imaging and Therapeutic Sciences: Nuclear Medicine Technology",
                "BSc in Medical Imaging and Therapeutic Sciences: Diagnostic Ultrasound",
                "Diploma in Somatology", "Advanced Diploma in Somatology",
                "Bachelor of Nursing", "Bachelor of Nursing (Extended)"));
        catalogue.put("Informatics and Design", List.of(
                "Diploma in Architectural Technology", "Diploma in Interior Design",
                "Diploma in Fashion", "Diploma in Visual Communication Design",
                "Diploma in Product Design", "Diploma in Jewellery Design and Manufacture",
                "Diploma in Urban and Regional Planning", "Diploma in Film Production",
                "Diploma in Information and Communication Technology",
                "Diploma in Information Technology", "Diploma in Applications Development"));
        catalogue.put("Engineering and the Built Environment", List.of(
                "Diploma in Chemical Engineering", "Bachelor of Engineering Technology in Chemical Engineering",
                "Diploma in Civil Engineering", "Bachelor of Engineering Technology in Civil Engineering",
                "Diploma in Geomatics (Surveying and Cartography)", "Diploma in Construction",
                "Diploma in Clothing and Textile Technology", "Diploma in Engineering Technology in Computer Engineering",
                "Diploma in Electrical Engineering", "Diploma in Mechanical Engineering",
                "Bachelor of Marine Engineering"));

        catalogue.forEach((fieldName, names) -> {
            StudyField field = fields.findByFieldNameIgnoreCase(fieldName)
                    .orElseGet(() -> fields.save(new StudyField(fieldName)));
            for (String name : names) {
                if (courses.findByStudyField_StudyFieldIdAndCourseNameIgnoreCase(
                        field.getStudyFieldId(), name).isEmpty()) {
                    courses.save(new Course(field, name, null));
                }
            }
        });

        List.of("Athlone", "Bellville", "Blouberg", "Bonteheuwel", "Cape Town CBD",
                "Claremont", "Delft", "Goodwood", "Gugulethu", "Khayelitsha",
                "Kuils River", "Langa", "Maitland", "Mitchells Plain", "Observatory",
                "Parow", "Rondebosch", "Salt River", "Sea Point", "Southern Suburbs",
                "Table View", "Woodstock", "Wynberg")
                .forEach(name -> areas.findByAreaNameIgnoreCaseAndCity(name, "Cape Town")
                        .orElseGet(() -> areas.save(new ResidentialArea(name))));
    }
}
