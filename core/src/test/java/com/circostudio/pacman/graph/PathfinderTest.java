package com.circostudio.pacman.graph;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathfinderTest {
    @Test
    void bfsReturnsShortestPath() {
        Graph graph = new Graph();
        Node a = new Node(0, 0);
        Node b = new Node(1, 0);
        Node c = new Node(2, 0);
        Node d = new Node(1, 1);
        graph.addEdge(a, b);
        graph.addEdge(b, c);
        graph.addEdge(b, d);
        graph.addEdge(d, c);
        assertEquals(List.of(a, b, c), Pathfinder.bfs(graph, a, c));
        assertEquals(4, Pathfinder.reachable(graph, a).size());
        assertTrue(Pathfinder.bfs(graph, a, new Node(9, 9)).isEmpty());
    }
}
