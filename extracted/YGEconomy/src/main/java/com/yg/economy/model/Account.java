package com.yg.economy.model;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** One player's economy data. */
public final class Account {

    private final UUID uuid;
    private String name;
    private double balance;
    private double bank;
    private String job = "";
    private long dailyLast;
    private final Map<String, Integer> keys = new HashMap<>();
    private final Map<String, Double> jobEarnings = new HashMap<>();
    private boolean dirty;

    public Account(UUID uuid, String name, double balance) {
        this.uuid = uuid;
        this.name = name == null ? "" : name;
        this.balance = balance;
    }

    public UUID uuid() {
        return uuid;
    }

    public String name() {
        return name;
    }

    public void name(String name) {
        if (name != null && !name.equals(this.name)) {
            this.name = name;
            dirty = true;
        }
    }

    public double balance() {
        return balance;
    }

    public void balance(double value) {
        this.balance = value;
        dirty = true;
    }

    public double bank() {
        return bank;
    }

    public void bank(double value) {
        this.bank = value;
        dirty = true;
    }

    public String job() {
        return job;
    }

    public void job(String job) {
        this.job = job == null ? "" : job;
        dirty = true;
    }

    public long dailyLast() {
        return dailyLast;
    }

    public void dailyLast(long value) {
        this.dailyLast = value;
        dirty = true;
    }

    public Map<String, Integer> keys() {
        return keys;
    }

    public int keys(String crate) {
        return keys.getOrDefault(crate.toLowerCase(), 0);
    }

    public void addKeys(String crate, int amount) {
        keys.merge(crate.toLowerCase(), amount, Integer::sum);
        dirty = true;
    }

    public boolean takeKey(String crate) {
        String id = crate.toLowerCase();
        int current = keys.getOrDefault(id, 0);
        if (current <= 0) {
            return false;
        }
        keys.put(id, current - 1);
        dirty = true;
        return true;
    }

    public Map<String, Double> jobEarnings() {
        return jobEarnings;
    }

    public void addJobEarning(String job, double amount) {
        jobEarnings.merge(job, amount, Double::sum);
        dirty = true;
    }

    public boolean dirty() {
        return dirty;
    }

    public void clean() {
        dirty = false;
    }
}
