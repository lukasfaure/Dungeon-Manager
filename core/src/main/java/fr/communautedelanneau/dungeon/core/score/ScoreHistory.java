package fr.communautedelanneau.dungeon.core.score;

import java.util.ArrayList;
import java.util.List;

public class ScoreHistory {
    private final List<WaveSummary> summaries = new ArrayList<>();

    public void addSummary(WaveSummary summary) {
        summaries.add(summary);
    }

    public List<WaveSummary> getSummaries() {
        return new ArrayList<>(summaries);
    }

    public int getTotalScore() {
        return summaries.stream().mapToInt(WaveSummary::score).sum();
    }

    public WaveSummary getLastSummary() {
        if (summaries.isEmpty()) return null;
        return summaries.get(summaries.size() - 1);
    }
}
