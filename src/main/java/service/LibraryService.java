package service;

import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import model.Library;
import model.loan.LoanRecord;
import model.base.Material;
import model.base.Member;

public class LibraryService {
    private final LoanService loanService;
    private final Library library;

    public LibraryService() {
        this(new Library(), new LoanService());
    }

    public LibraryService(LoanService loanService) {
        this(new Library(), loanService);
    }

    public LibraryService(Library library, LoanService loanService) {
        if (library == null) {
            throw new InvalidOperationException("Library cannot be null.");
        }
        if (loanService == null) {
            throw new InvalidOperationException("LoanService cannot be null.");
        }
        this.library = library;
        this.loanService = loanService;
    }

    public void addMaterial(Material material) {
        library.addMaterial(material);
    }

    public void registerMember(Member member) {
        library.registerMember(member);
    }

    public LoanRecord borrowMaterial(String loanId, String memberId, String materialId, LocalDate loanDate) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        if (library.hasLoanRecord(loanId.trim())) {
            throw new InvalidOperationException("Loan record already exists with ID: " + loanId.trim());
        }

        Member member = library.findMember(memberId);
        Material material = library.findMaterial(materialId);

        LoanRecord record = loanService.borrowMaterial(loanId, member, material, loanDate);
        library.addLoanRecord(record);
        return record;
    }

    public BigDecimal returnMaterial(String loanId, LocalDate returnDate) {
        LoanRecord record = library.findLoanRecord(loanId);
        Member member = library.findMember(record.getMemberId());
        Material material = library.findMaterial(record.getMaterialId());

        return loanService.returnMaterial(record, member, material, returnDate);
    }

    public BigDecimal calculateLateFee(String loanId, LocalDate referenceDate) {
        LoanRecord record = library.findLoanRecord(loanId);
        Member member = library.findMember(record.getMemberId());
        Material material = library.findMaterial(record.getMaterialId());

        return loanService.calculateLateFee(record, member, material, referenceDate);
    }

    public void payPenalty(String memberId, BigDecimal amount) {
        Member member = library.findMember(memberId);
        loanService.payPenalty(member, amount);
    }

    public Material findMaterial(String materialId) {
        return library.findMaterial(materialId);
    }

    public Member findMember(String memberId) {
        return library.findMember(memberId);
    }

    public LoanRecord findLoanRecord(String loanId) {
        return library.findLoanRecord(loanId);
    }

    public Map<String, Material> getAllMaterials() {
        return library.getAllMaterials();
    }

    public Map<String, Member> getAllMembers() {
        return library.getAllMembers();
    }

    public Map<String, LoanRecord> getAllLoanRecords() {
        return library.getAllLoanRecords();
    }
}