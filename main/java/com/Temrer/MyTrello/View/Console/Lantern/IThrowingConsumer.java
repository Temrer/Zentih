package com.Temrer.MyTrello.View.Console.Lantern;

import java.io.IOException;

@FunctionalInterface
public interface IThrowingConsumer<T> {
    void accept(T t) throws IOException;
}