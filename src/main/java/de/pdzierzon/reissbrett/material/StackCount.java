package de.pdzierzon.reissbrett.material;

/**
 * A number of items, split into full stacks.
 *
 * @param stacks number of full stacks
 * @param rest   items that do not fill another stack
 */
public record StackCount(long stacks, int rest) {
    /** @param maxStackSize how many of the items fit into one slot */
    public static StackCount of(long count, int maxStackSize) {
        return new StackCount(count / maxStackSize, (int) (count % maxStackSize));
    }
}
