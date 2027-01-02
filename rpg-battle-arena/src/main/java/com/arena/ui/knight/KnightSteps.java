package com.arena.ui.knight;

// How the Frostfire Knight stands, starts to walk, walks and stops, so each picture fits to the one before:
// standing -> start -> walking -> stop -> standing. He can walk forward and backward.
// He can only do something new at the end of a breath or a step. So every attack begins in the same pose.
public class KnightSteps {
    private final int LOOP_PICTURES = 12; // standing (one breath) and walking (two steps)
    private final double STAND_TIME = 0.13; // seconds per picture
    private final double WALK_TIME = 0.085; // fits his speed, so his feet don't slide
    private final double HURRY = 5; // he finishes his breath this many times faster when he wants to do something

    private final int SWITCH_PICTURES = 4; // for starting, and for each way of stopping
    private final double SWITCH_TIME = 0.055; // seconds per picture
    private final int FIRST_PICTURE = 3; // after starting, he goes on with this walking picture
    private final int[] STOP_PICTURES = { 8, 11, 2 }; // he can stop after these walking pictures: his feet fit there

    private String state = "Idle"; // or "Start", "Walk", "Stop": the names of the pictures
    private int way = 1; // 1: he walks forward, -1: backward
    private double time = 0; // seconds since this state started
    private int stopRow = 0; // after which of the three walking pictures he stopped
    private boolean isReady = false;
    private boolean hasStepped = false;

    // Called every frame while he doesn't attack. wantedWay: 1 forward, -1 backward, 0 he wants to stand.
    public void update(double dt, int wantedWay, boolean wantsToAttack) {
        isReady = false;
        hasStepped = false;
        int lastPicture = getPicture();
        boolean isInHurry = state.equals("Idle") && (wantedWay != 0 || wantsToAttack);
        time += isInHurry ? dt * HURRY : dt;

        if (state.equals("Walk")) {
            if (getPicture() != lastPicture)
                finishWalkPicture(lastPicture, wantedWay == way);
        } else if (state.equals("Start")) {
            if (time >= SWITCH_PICTURES * SWITCH_TIME) {
                change("Walk");
                time = FIRST_PICTURE * WALK_TIME;
                finishWalkPicture(FIRST_PICTURE - 1, wantedWay == way);
            }
        } else if (time >= getStandingTime()) { // the end of a breath, or he just stopped
            if (wantsToAttack) {
                isReady = true;
            } else if (wantedWay != 0) {
                way = wantedWay;
                change("Start");
            } else {
                change("Idle");
            }
        }
    }

    // After a walking picture: does a foot hit the floor now? Can he stop here?
    private void finishWalkPicture(int picture, boolean wantsToWalk) {
        int early = way > 0 ? 1 : 2; // backward, his foot is on the floor one picture earlier
        hasStepped = (picture + early) % (LOOP_PICTURES / 2) == 0;
        int row = getStopRow(picture);
        if (!wantsToWalk && row >= 0) {
            stopRow = row;
            change("Stop");
        }
    }

    // Which way of stopping fits after this walking picture? -1: none
    private int getStopRow(int picture) {
        for (int i = 0; i < STOP_PICTURES.length; i++) {
            if (STOP_PICTURES[i] == picture)
                return i;
        }
        return -1;
    }

    private double getStandingTime() {
        return state.equals("Stop") ? SWITCH_PICTURES * SWITCH_TIME : LOOP_PICTURES * STAND_TIME;
    }

    private void change(String newState) {
        state = newState;
        time = 0;
    }

    // After an attack he stands still, from the first picture on
    public void reset() {
        change("Idle");
    }

    // He stands at the end of a breath: after so many seconds an attack can begin
    public void standFor(double seconds) {
        change("Idle");
        time = LOOP_PICTURES * STAND_TIME - seconds;
    }

    // He has already stood there for so many seconds
    public void standSince(double seconds) {
        change("Idle");
        time = seconds;
    }

    // Where does he walk now? 1: forward, -1: backward, 0: he stands
    public int getWay() {
        return state.equals("Idle") ? 0 : way;
    }

    // True in the moment when an attack can begin
    public boolean isReady() {
        return isReady;
    }

    // True in the moment when a foot hits the floor
    public boolean hasStepped() {
        return hasStepped;
    }

    // There are only pictures between two sides for standing and walking
    public boolean canTurn() {
        return state.equals("Idle") || state.equals("Walk");
    }

    // From 0 to 1: he gets faster at the start and slower at the end
    public double getSpeed() {
        double part = Math.min(time / (SWITCH_PICTURES * SWITCH_TIME), 1);
        return switch (state) {
            case "Start" -> part;
            case "Walk" -> 1;
            case "Stop" -> 1 - part;
            default -> 0;
        };
    }

    // For how many more seconds he walks (at full speed) if he wants to stop now
    public double getTimeToStop() {
        double stopTime = SWITCH_PICTURES * SWITCH_TIME / 2; // he gets slower, so he needs only half the way
        if (!state.equals("Walk"))
            return state.equals("Start") ? 2 * stopTime : 0;
        int pictures = 1;
        while (getStopRow((getPicture() + pictures - 1) % LOOP_PICTURES) < 0)
            pictures++;
        return pictures * WALK_TIME + stopTime;
    }

    public String getPictureName() {
        return getWay() < 0 ? state + "Back" : state;
    }

    public int getPicture() {
        if (state.equals("Idle"))
            return (int) (time / STAND_TIME) % LOOP_PICTURES;
        if (state.equals("Walk"))
            return (int) (time / WALK_TIME) % LOOP_PICTURES;
        int picture = Math.min((int) (time / SWITCH_TIME), SWITCH_PICTURES - 1);
        return state.equals("Stop") ? stopRow * SWITCH_PICTURES + picture : picture;
    }
}
