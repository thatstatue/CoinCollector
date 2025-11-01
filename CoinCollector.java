package CoinCollector;

import java.util.*;

public class CoinCollector {

    static int n, X, Y, Z, count;
    static int t;
    static int[][][] coinTable;
    static int maxCoins = 0;
    static Position[][] robotPaths;
    static Position[] robotPathsStart;
    static ArrayList<Position> coinsList = new ArrayList<>();
    static PositionList coins = new PositionList();

    public static class Position {
        int x, y, z;
        Position next, previous;

        public Position(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public boolean equals(Object object) {// instead of mapping set equal if x,y,z are identical
            if (object == null || getClass() != object.getClass()) return false;
            Position p = (Position) object;
            return x == p.x && y == p.y && z == p.z;
        }
    }

    public static class PositionList {
        private Position first;
        private Position last;
        private int size;

        public void addLast(Position p) {
            if (p == null) return;
            p.previous = last;
            p.next = null;

            if (last != null) {
                last.next = p;
            }
            last = p;

            if (first == null) {
                first = p;
            }
            size++;
        }
        public void removeLast() {
            if (last == null) return;

            Position removed = last;
            last = last.previous;

            if (last != null) {
                last.next = null;
            } else {
                first = null;
            }

            removed.previous = null;
            size--;
        }

        public void addBefore(Position p, Position parent) {
            if (p == null || parent == null) return;

            parent.next = p;
            parent.previous = p.previous;

            if (p.previous != null) {
                p.previous.next = parent;
            } else {
                first = parent;
            }

            p.previous = parent;
            size++;
        }

        public void removeBefore(Position p) {
            if (p == null || p.previous == null) return;

            Position removed = p.previous;
            Position newPrev = removed.previous;
            p.previous = newPrev;

            if (newPrev != null) {
                newPrev.next = p;
            } else {
                first = p;
            }

            removed.next = null;
            removed.previous = null;
            size--;
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public Position getFirst() {
            return first;
        }

    }


    public static void main(String[] args) {
        inputSet();
        if (n < 1 || Math.min(Z, Math.min(Y, X)) == 0) maxCoins = 0;
        else if (n >= Y * X || (n >= Y && (X * Z) / (n / Y) <= t + 1)) {
            countCoins();
            maxCoins = count;
        } else {
            init();
            if (count == X*Y*Z) maxCoins = ((t+1)*n);
            else {
                shortestPath();
            }
        }
        System.out.println(maxCoins);
    }

    static Scanner sc = new Scanner(System.in);

    private static void inputSet() {
        n = sc.nextInt();
        X = sc.nextInt();
        Y = sc.nextInt();
        Z = sc.nextInt();
        t = Math.max(X, Math.max(Y, Z));
    }

    private static void init() {

        robotPaths = new Position[n][t + 1];
        robotPathsStart = new Position[n];
        initialRobotPositions();
        initCoinTable();
    }

    private static void countCoins() {
        for (int k = 0; k < Z; k++) {
            for (int i = 0; i < X; i++) {
                for (int j = 0; j < Y; j++) {
                    int temp = sc.nextInt();
                    if (temp == 1) {
                        if ((t + 1) * n >= count) coinsList.add(new Position(i, j, k)); //todo needed or not
                        count++;
                    }
                }
            }
        }
    }

    private static void initCoinTable() {
        coinTable = new int[Z][X][Y]; //z, x, y
        for (int k = 0; k < Z; k++) {
            for (int i = 0; i < X; i++) {
                for (int j = 0; j < Y; j++) {
                    int temp = sc.nextInt();
                    if (temp == 0) coinTable[k][i][j] = 0;
                    else {
                        coinTable[k][i][j] = count + 1;
                        if ((t + 1) * n >= count) {
                            coinsList.add(new Position(i, j, k)); //todo needed or not
                        }
                        count++;
                    }
                }
            }
        }
    }

    private static void shortestPath() {

        ArrayList<Position> tempCoins = new ArrayList<>();

        for (Position position : coinsList) {
            for (Position robot : robotPathsStart) {
                if (distance(position, robot) <= t) {
                    tempCoins.add(position);
                    break;
                }
            }
        }
        tempCoins.sort((p1, p2) -> {
            int d1 =  p1.x + p1.y + p1.z;
            int d2 = p2.x + p2.y+ p2.z;
            return Integer.compare(d1, d2); // sort increasing
        });

        for (Position position : tempCoins) {
            for (Position robot : robotPathsStart) {
                if (distance(position, robot) <= t) {
                    coins.addLast(position);
                    break;
                }
            }
        }

        sp(coins, 0, new int[n], robotPathsStart);

    }

    private static void sp(PositionList coinsList, int collects, int[] steps, Position[] robotsNow) {
        boolean hasMove = false;
        for (int i = 0; i < n; i++) {
            if (steps[i] <= t) {
                hasMove = true;
                break;
            }
        }
        if (!hasMove || coinsList.isEmpty()) {
            maxCoins = Math.max(maxCoins, collects);
            return;
        }
        if (collects + coinsList.size() <= maxCoins) return;
        for (int i = 0; i < n; i++) {
            if (steps[i] > t) continue;
            if (maxCoins>= count) break;
            Position coin = coinsList.getFirst();
            while (coin != null) {
                int dist = distance(robotsNow[i], coin);
                if (steps[i] + dist <= t) {
                    Position parent = coin;
                    coin = coin.next;
                    if(coin == null){
                        coinsList.removeLast();
                    }else {
                        coinsList.removeBefore(coin);
                    }
                    Position prevPos = robotsNow[i];
                    int prevStep = steps[i];

                    robotsNow[i] = parent;
                    steps[i] += dist;

                    sp(coinsList, collects + 1, steps, robotsNow);

                    // backtrack
                    if(coin==null){
                        coinsList.addLast(parent);
                    }else {
                        coinsList.addBefore(coin, parent);
                    }
                    coin = parent;
                    robotsNow[i] = prevPos;
                    steps[i] = prevStep;
                } else {
//todo prune
                }
                coin = coin.next;
            }

        }

        maxCoins = Math.max(maxCoins, collects);
    }


    private static void initialRobotPositions() {
        for (int i = 0; i < n; i++) {
            int y = i % Y;
            int x = (i / Y) % X;
            int z = i / (X * Y);
            robotPaths[i][0] = new Position(x, y, z);
            robotPathsStart[i] = robotPaths[i][0];
        }
    }

    private static int distance(Position p1, Position p2) {
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y) + Math.abs(p1.z - p2.z);
    }

}
