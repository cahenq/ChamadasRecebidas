package com.unir.chamadasrecebidas;

public class IncomingNumber {
    private final long id;
    private final String number;
    private final String name;
    private final int count;

    public IncomingNumber(long id, String number, String name, int count) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.count = count;
    }

    public long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }
}
