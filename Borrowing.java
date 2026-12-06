
package com.mycompany.projectfinal;

/**
 *
 * @author iffath
 */
import java.io.Serializable;
import java.util.Date;

public class Borrowing implements Serializable 
{
    
    private static final long serialVersionUID = -7440060675531546155L;

    
    public static final int MAX_RENEWALS = 2;

    private String borrowingId;
    private String bookIsbn;
    private String memberId;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private BorrowingStatus status;
    private int renewalCount;
    private double fineAmount;
    private boolean finePaid;
    
    public enum BorrowingStatus 
    {
        ACTIVE, RETURNED, OVERDUE
    }
    
    public Borrowing() {}
    
    public Borrowing(String borrowingId, String bookIsbn, String memberId, 
                     Date borrowDate, Date dueDate) 
    {
        this.borrowingId = borrowingId;
        this.bookIsbn = bookIsbn;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = BorrowingStatus.ACTIVE;
    }
    
    public String getBorrowingId() { return borrowingId; }
    public void setBorrowingId(String borrowingId) { this.borrowingId = borrowingId; }
    
    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }
    
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    
    public Date getBorrowDate() { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }
    
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    
    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }
    
    public BorrowingStatus getStatus() { return status; }
    public void setStatus(BorrowingStatus status) { this.status = status; }
    
    public int getRenewalCount() { return renewalCount; }
    public void setRenewalCount(int renewalCount) { this.renewalCount = renewalCount; }

    
    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }

    public boolean isFinePaid() { return finePaid; }
    public void setFinePaid(boolean finePaid) { this.finePaid = finePaid; }

    public void returnBook() {
        returnBook(new Date());
    }

    public void returnBook(Date returnedOn) {
        this.returnDate = returnedOn;
        this.status = BorrowingStatus.RETURNED;
    }

    /** True while the book is still out (ACTIVE or OVERDUE). */
    public boolean isOpen() {
        return status == BorrowingStatus.ACTIVE || status == BorrowingStatus.OVERDUE;
    }

    public boolean isOverdue() {
        return isOverdue(new Date());
    }

    public boolean isOverdue(Date asOf) {
        return isOpen() && asOf.after(dueDate);
    }

    public boolean canRenew() {
        return isOpen() && renewalCount < MAX_RENEWALS;
    }
    
    @Override
    public String toString() {
        return "Borrowing ID: " + borrowingId + " - Book: " + bookIsbn + " - Member: " + memberId;
    }
}
