package com.packetanalyzer.model;

import java.util.Objects;

/** Identifies a network flow using source/destination IP, ports and protocol. */
public final class FiveTuple {
    public final long srcIp;
    public final long dstIp;
    public final int srcPort;
    public final int dstPort;
    public final int protocol;

    public FiveTuple(long srcIp, long dstIp, int srcPort, int dstPort, int protocol) {
        this.srcIp = srcIp;
        this.dstIp = dstIp;
        this.srcPort = srcPort;
        this.dstPort = dstPort;
        this.protocol = protocol;
    }

    public FiveTuple reverse() {
        return new FiveTuple(dstIp, srcIp, dstPort, srcPort, protocol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FiveTuple)) return false;
        FiveTuple that = (FiveTuple) o;
        return srcIp == that.srcIp && dstIp == that.dstIp
                && srcPort == that.srcPort && dstPort == that.dstPort
                && protocol == that.protocol;
    }

    @Override
    public int hashCode() {
        return Objects.hash(srcIp, dstIp, srcPort, dstPort, protocol);
    }

    @Override
    public String toString() {
        String proto = protocol == 6 ? "TCP" : protocol == 17 ? "UDP" : "?";
        return String.format("%s:%d -> %s:%d (%s)",
                formatIp(srcIp), srcPort, formatIp(dstIp), dstPort, proto);
    }

    private static String formatIp(long ip) {
        return String.format("%d.%d.%d.%d",
                ip & 0xffL,
                (ip >>> 8) & 0xffL,
                (ip >>> 16) & 0xffL,
                (ip >>> 24) & 0xffL);
    }
}
