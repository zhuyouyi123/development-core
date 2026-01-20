package com.dev.common.pojo.bo;

/**
 * 二元组
 */
public class Pair<A, B> {

    public A fst;
    public B snd;

    public Pair(A var1, B var2) {
        this.fst = var1;
        this.snd = var2;
    }

    @Override
    public String toString() {
        return "Pair[" + this.fst + "," + this.snd + "]";
    }

    private static boolean equals(Object var0, Object var1) {
        return var0 == null && var1 == null || var0 != null && var0.equals(var1);
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof Pair && equals(this.fst, ((Pair) var1).fst) && equals(this.snd, ((Pair) var1).snd);
    }

    @Override
    public int hashCode() {
        return this.fst == null ? (this.snd == null ? 0 : this.snd.hashCode() + 1) : (this.snd == null ? this.fst.hashCode() + 2 : this.fst.hashCode() * 17 + this.snd.hashCode());
    }

    public static <A, B> Pair<A, B> of(A var0, B var1) {
        return new Pair(var0, var1);
    }
}
