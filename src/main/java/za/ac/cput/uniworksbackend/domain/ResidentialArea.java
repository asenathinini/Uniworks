package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "residential_areas", uniqueConstraints = @UniqueConstraint(
        name = "uk_residential_area_name", columnNames = {"area_name", "city"}))
public class ResidentialArea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "area_id")
    private Long areaId;

    @Column(name = "area_name", nullable = false, length = 120)
    private String areaName;

    @Column(nullable = false, length = 100)
    private String city = "Cape Town";

    @Column(nullable = false)
    private boolean active = true;

    protected ResidentialArea() {}

    public ResidentialArea(String areaName) {
        this.areaName = areaName;
        this.city = "Cape Town";
        this.active = true;
    }

    public Long getAreaId() { return areaId; }
    public String getAreaName() { return areaName; }
    public String getCity() { return city; }
    public boolean isActive() { return active; }
}
