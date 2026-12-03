package tn.univ.unievents.dto.stats;

/** Une ligne de graphique : un libellé et un nombre. */
public record CountByLabel(String label, long count) {
}
