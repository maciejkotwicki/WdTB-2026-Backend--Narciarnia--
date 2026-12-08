package pl.wsb.narciarnia.equipment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EquipmentSpecification {

    @Column(name = "min_height_cm")
    private Integer minHeightCm;

    @Column(name = "max_height_cm")
    private Integer maxHeightCm;

    @Column(name = "recommended_level", length = 60)
    private String recommendedLevel;

    protected EquipmentSpecification() {
    }

    public EquipmentSpecification(Integer minHeightCm, Integer maxHeightCm, String recommendedLevel) {
        this.minHeightCm = minHeightCm;
        this.maxHeightCm = maxHeightCm;
        this.recommendedLevel = recommendedLevel;
    }

    public Integer getMinHeightCm() {
        return minHeightCm;
    }

    public Integer getMaxHeightCm() {
        return maxHeightCm;
    }

    public String getRecommendedLevel() {
        return recommendedLevel;
    }
}
