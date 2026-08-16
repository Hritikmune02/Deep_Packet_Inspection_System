package com.packetanalyzer.model;

import java.time.Instant;

/** Mutable state and statistics for one tracked network flow. */
public class Connection {
    public enum State { NEW, ESTABLISHED, CLASSIFIED, BLOCKED, CLOSED }
    public enum Action { FORWARD, DROP, INSPECT, LOG_ONLY }

    public FiveTuple tuple;
    public State state = State.NEW;
    public AppType appType = AppType.UNKNOWN;
    public String sni = "";

    public long packetsIn;
    public long packetsOut;
    public long bytesIn;
    public long bytesOut;

    public Instant firstSeen;
    public Instant lastSeen;
    public Action action = Action.FORWARD;

    public boolean synSeen;
    public boolean synAckSeen;
    public boolean finSeen;

    public Connection(FiveTuple tuple) {
        this.tuple = tuple;
        this.firstSeen = Instant.now();
        this.lastSeen = firstSeen;
    }
}
