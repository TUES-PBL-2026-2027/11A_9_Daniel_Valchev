
package yenpot.model;

import java.util.Objects;

public class Money {

    private final long cents;

    public Money(long cents) {
        if (cents < 0) {
            throw new IllegalArgumentException(
                    "Money amount cannot be negative"
            );
        }

        this.cents = cents;
    }

    public long getCents() {
        return cents;
    }

    public Money add(Money other) {
        return new Money(Math.addExact(this.cents, other.cents));
    }

    public Money subtract(Money other) {
        return new Money(Math.subtractExact(this.cents, other.cents));
    }

    public boolean isGreaterThan(Money other) {
        return this.cents > other.cents;
    }

    public boolean isEqualTo(Money other) {
        return this.cents == other.cents;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Money other)) {
            return false;
        }

        return cents == other.cents;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cents);
    }

    @Override
    public String toString() {
        return String.format("%.2f", cents / 100.0);
    }
}
