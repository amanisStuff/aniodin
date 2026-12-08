package com.example;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class Sample {
    private String name;
    private int count;
    private final List<String> items = new ArrayList<>();

    public Sample(String name, int count) {
        this.name = name;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public int compute(int input) {
        int result = 0;
        if (input < 0) {
            return -1;
        }
        for (int i = 0; i < input; i++) {
            if (i % 2 == 0 && input > 10) {
                result += i;
            } else if (i % 3 == 0 || input == 5) {
                result -= i;
            } else {
                result += 1;
            }
        }
        switch (input) {
            case 0:
                result = 0;
                break;
            case 1:
                result = 1;
                break;
            default:
                result = result * 2;
        }
        return result;
    }

    public void process(List<String> values) {
        if (values == null) {
            throw new IllegalArgumentException("values");
        }
        for (String v : values) {
            if (v == null) {
                continue;
            }
            try {
                int n = Integer.parseInt(v);
                if (n > 0) {
                    items.add(v);
                }
            } catch (NumberFormatException e) {
                // skip invalid
            }
        }
    }

    public boolean isReady() {
        return name != null && !name.isEmpty() && count > 0 ? true : false;
    }
}
