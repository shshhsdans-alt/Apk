package com.fcautoplay;

/** Lightweight attacking decisions; this is a heuristic, not a trained model. */
public final class AttackPolicy {
    public enum Action { SPRINT, PASS, SHOOT }
    public static final class Decision {
        public final Action action;
        public final float vertical;
        Decision(Action action, float vertical) { this.action=action; this.vertical=vertical; }
    }

    public static Decision decide(float playerY, int step, boolean shootingRange) {
        // Steer toward the middle only near the edges of the visible pitch.
        float vertical=playerY<.28f ? .035f : playerY>.60f ? -.035f : 0f;
        if (shootingRange && step%3==0) return new Decision(Action.SHOOT,vertical);
        if (step%4==0) return new Decision(Action.PASS,vertical);
        return new Decision(Action.SPRINT,vertical);
    }
    private AttackPolicy() {}
}
