package id.ac.pnb.siakad.shared.application.port;

import java.util.function.Supplier;

/**
 * Application-layer abstraction for running work inside a database transaction
 * without depending on a specific persistence/transaction technology.
 *
 * <p>
 * This keeps transaction boundaries in the application layer (use cases)
 * while hiding the Spring {@code TransactionTemplate} behind a port, so domain
 * and application code stay framework-agnostic and easily testable.
 *
 * <p>
 * Choosing a method:
 * <ul>
 * <li>{@link #doInTransaction} — the default. Joins the caller's transaction
 * if one is active (REQUIRED), otherwise starts a new one.</li>
 * <li>{@link #doInNewTransaction} — always runs in its own independent
 * transaction (REQUIRES_NEW). Use when there must be no coupling to an
 * ambient transaction, e.g. inside an {@code AFTER_COMMIT} event callback.</li>
 * </ul>
 *
 * <p>
 * The action runs synchronously on the calling thread. It commits when the
 * action returns normally and rolls back if it throws a runtime exception.
 */
public interface PersistenceGateway {

  /**
   * Runs the action in a transaction and returns its result, joining the
   * caller's transaction if one is already active (REQUIRED), otherwise
   * starting a new one. Commits on normal return, rolls back on exception.
   *
   * @param action the work to perform; its return value is propagated to the
   *               caller
   * @param <T>    the result type
   */
  <T> T doInTransaction(Supplier<T> action);

  /**
   * Runs the action in a transaction with no return value, joining the caller's
   * transaction if one is already active (REQUIRED), otherwise starting a new
   * one. Commits on normal return, rolls back on exception.
   *
   * @param action the work to perform
   */
  void doInTransaction(Runnable action);

  /**
   * Runs the action in a brand-new, independent transaction (REQUIRES_NEW),
   * suspending any transaction/resources currently bound to the thread.
   *
   * <p>
   * Required when persisting from inside an {@code @TransactionalEventListener}
   * {@code AFTER_COMMIT} callback: the originating transaction has committed but
   * its resources are still bound to the thread, so a plain REQUIRED transaction
   * would participate in the already-completed transaction and silently fail to
   * commit.
   */
  <T> T doInNewTransaction(Supplier<T> action);

  void doInNewTransaction(Runnable action);
}
