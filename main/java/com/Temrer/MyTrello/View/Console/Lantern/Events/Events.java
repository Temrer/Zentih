package com.Temrer.MyTrello.View.Console.Lantern.Events;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Events {
   private static final Map<Class<?>, Set<Consumer<?>>> _events = new HashMap<>();

    public static <T> void registerEvent(Class<T> eventType, Consumer<T> listener) {
        _events.computeIfAbsent(eventType, k -> new HashSet<>()).add(listener);
    }

    public static <T> void trigger(T event) {
        Class<?> eventType = event.getClass();

        if (_events.containsKey(eventType)) {
            for( Consumer<?> rawListener : _events.get(eventType) ) {
                @SuppressWarnings("unchecked")
                Consumer<T> listener = (Consumer<T>) rawListener;
                listener.accept(event);
            }
        }
    }
}
