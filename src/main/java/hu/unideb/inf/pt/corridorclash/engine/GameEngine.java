package hu.unideb.inf.pt.corridorclash.engine;

import hu.unideb.inf.pt.corridorclash.ai.MoveStrategy;
import hu.unideb.inf.pt.corridorclash.ai.RandomLegalMoveStrategy;
import hu.unideb.inf.pt.corridorclash.log.GameEvent;
import hu.unideb.inf.pt.corridorclash.log.GameEventListener;
import hu.unideb.inf.pt.corridorclash.model.Board;
import hu.unideb.inf.pt.corridorclash.model.Move;
import hu.unideb.inf.pt.corridorclash.model.Player;
import hu.unideb.inf.pt.corridorclash.model.Vehicle;
import hu.unideb.inf.pt.corridorclash.model.VehicleRole;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Runs a two-player duel: human first, then the machine strategy.
 */
public final class GameEngine {
    private final MoveGenerator generator;
    private final WinChecker winChecker;
    private final MoveStrategy machineStrategy;
    private final List<GameEventListener> listeners = new ArrayList<>();
    private Board board;
    private Player current = Player.HUMAN;
    private GameState state = GameState.IN_PROGRESS;
    private Player winner;
    private int ply;

    /**
     * Creates an engine with uniform random machine play.
     *
     * @param board starting position (copied)
     */
    public GameEngine(Board board) {
        this(board, new RandomLegalMoveStrategy(), new MoveGenerator(), new WinChecker());
    }

    /**
     * Creates an engine with a custom strategy (tests inject a seeded RNG).
     *
     * @param board            starting position
     * @param machineStrategy  machine chooser
     * @param generator        legal-move enumerator
     * @param winChecker       terminal detector
     */
    public GameEngine(Board board, MoveStrategy machineStrategy, MoveGenerator generator, WinChecker winChecker) {
        this.board = Objects.requireNonNull(board).copy();
        this.board.validateIntegrity();
        this.machineStrategy = Objects.requireNonNull(machineStrategy);
        this.generator = Objects.requireNonNull(generator);
        this.winChecker = Objects.requireNonNull(winChecker);
        emit(null, null, "Game start. Human (Hero A) moves first.");
    }

    /**
     * Subscribes an observer to the journal.
     *
     * @param listener observer
     */
    public void addListener(GameEventListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    /**
     * @return live board
     */
    public Board board() {
        return board;
    }

    /**
     * @return side to move
     */
    public Player current() {
        return current;
    }

    /**
     * @return lifecycle
     */
    public GameState state() {
        return state;
    }

    /**
     * @return winner if finished
     */
    public Optional<Player> winner() {
        return Optional.ofNullable(winner);
    }

    /**
     * @return completed slides
     */
    public int ply() {
        return ply;
    }

    /**
     * @return legal slides in this position
     */
    public List<Move> legalMoves() {
        return generator.allLegal(board);
    }

    /**
     * Plays a human (or any) slide when it is legal.
     *
     * @param move candidate
     * @return result
     */
    public TurnResult play(Move move) {
        ensureInProgress();
        if (!generator.isLegal(board, move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        return applyLegal(move, current);
    }

    /**
     * Lets the machine pick uniformly among legal successors.
     *
     * @return result
     */
    public TurnResult playMachine() {
        ensureInProgress();
        if (current != Player.MACHINE) {
            throw new IllegalStateException("It is not the machine's turn");
        }
        List<Move> legal = legalMoves();
        if (legal.isEmpty()) {
            state = GameState.DRAW;
            emit(Player.MACHINE, null, "No legal moves. Draw.");
            return new TurnResult(null, Player.MACHINE, state, Optional.empty());
        }
        Move chosen = machineStrategy.choose(board, legal)
                .orElseThrow(() -> new IllegalStateException("Strategy returned empty"));
        return applyLegal(chosen, Player.MACHINE);
    }

    private TurnResult applyLegal(Move move, Player player) {
        Vehicle before = board.require(move.vehicleId());
        generator.apply(board, move);
        ply++;
        emit(player, move, player + " played " + move.toCommand());
        if (move.exitsBoard()) {
            Player w = winChecker.winnerForExiting(before);
            winner = w;
            state = GameState.FINISHED;
            emit(player, move, "Hero " + before.id() + " left through its portal. Winner: " + w);
            return new TurnResult(move, player, state, Optional.of(w));
        }
        if (generator.allLegal(board).isEmpty()) {
            state = GameState.DRAW;
            emit(player, move, "Position has no legal slides. Draw.");
            return new TurnResult(move, player, state, Optional.empty());
        }
        current = (player == Player.HUMAN) ? Player.MACHINE : Player.HUMAN;
        return new TurnResult(move, player, state, Optional.empty());
    }

    private void ensureInProgress() {
        if (state != GameState.IN_PROGRESS) {
            throw new IllegalStateException("Game is already " + state);
        }
    }

    private void emit(Player player, Move move, String message) {
        GameEvent event = new GameEvent(Instant.now(), player, move, message);
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    /**
     * Convenience: role of a hero id.
     *
     * @param id vehicle id
     * @return role if that vehicle is a hero
     */
    public Optional<VehicleRole> heroRole(String id) {
        return board.find(id).map(Vehicle::role).filter(r -> r != VehicleRole.OBSTACLE);
    }
}
