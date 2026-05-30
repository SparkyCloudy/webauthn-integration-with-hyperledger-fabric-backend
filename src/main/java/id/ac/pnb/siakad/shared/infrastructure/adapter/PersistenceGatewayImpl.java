package id.ac.pnb.siakad.shared.infrastructure.adapter;

import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;

import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;

@Component
public class PersistenceGatewayImpl implements PersistenceGateway {

  private final TransactionTemplate transactionTemplate;
  private final TransactionTemplate newTransactionTemplate;

  public PersistenceGatewayImpl(TransactionTemplate transactionTemplate) {
    this.transactionTemplate = transactionTemplate;
    // A dedicated REQUIRES_NEW template sharing the same transaction manager.
    this.newTransactionTemplate = new TransactionTemplate(transactionTemplate.getTransactionManager());
    this.newTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
  }

  @Override
  public <T> T doInTransaction(Supplier<T> action) {
    try {
      return transactionTemplate.execute(status -> action.get());
    } catch (TransactionException e) {
      throw new RuntimeException("Transaction execution failed: " + e.getMessage(), e);
    }
  }

  @Override
  public void doInTransaction(Runnable action) {
    try {
      transactionTemplate.executeWithoutResult(status -> action.run());
    } catch (TransactionException e) {
      throw new RuntimeException("Transaction execution failed: " + e.getMessage(), e);
    }
  }

  @Override
  public <T> T doInNewTransaction(Supplier<T> action) {
    try {
      return newTransactionTemplate.execute(status -> action.get());
    } catch (TransactionException e) {
      throw new RuntimeException("Transaction execution failed: " + e.getMessage(), e);
    }
  }

  @Override
  public void doInNewTransaction(Runnable action) {
    try {
      newTransactionTemplate.executeWithoutResult(status -> action.run());
    } catch (TransactionException e) {
      throw new RuntimeException("Transaction execution failed: " + e.getMessage(), e);
    }
  }
}
