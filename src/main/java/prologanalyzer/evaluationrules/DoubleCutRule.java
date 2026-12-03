package prologanalyzer.evaluationrules;

import java.util.*;

import prologanalyzer.*;
import prologanalyzer.structure.*;
import prologparser.*;

public class DoubleCutRule implements SymbolicEvaluationRule {

    public static final DoubleCutRule INSTANCE = new DoubleCutRule();

    private DoubleCutRule() {}

    @Override
    public List<SymbolicEvaluationResult> apply(final AbstractState state, final GlobalState global) {
        if (state.goal.size() != 1 || !state.goal.getFirst().hasTerm() || state.goal.getFirst().hasClause()) {
            return List.of();
        }
        final PrologTerm term = state.goal.getFirst().getTerm();
        if (!Terms.isConjunction(term)) {
            return List.of();
        }
        final List<PrologTerm> conjuncts = Terms.getConjuncts(term);
        if (conjuncts.size() <= 2) {
            return List.of();
        }
        if (
            !Terms.isCut(conjuncts.getLast()) || !Terms.isCut(conjuncts.get(conjuncts.size() - 2))
        ) {
            return List.of();
        }
        final PrologTerm reduced = Terms.createConjunction(conjuncts.stream().limit(conjuncts.size() - 1).toList());
        return List.of(
            new SymbolicEvaluationResult(
                new AbstractState(
                    List.of(new TermGoalElement(reduced)),
                    state.knowledge
                ).restrictKnowledgeToExistingVariables(),
                new PrologSubstitution()
            )
        );
    }

    @Override
    public String getDOTColor() {
        return "violet";
    }

    @Override
    public String toString() {
        return "DOUBLECUT";
    }
}
