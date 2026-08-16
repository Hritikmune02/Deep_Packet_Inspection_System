package com.packetanalyzer.model;

/** Container for one raw packet read from a classic PCAP file. */
public class RawPacket {
    public long tsSec;
    public long tsUsec;
    public long inclLen;
    public long origLen;
    public byte[] data;
}
