package service;

import exception.record.RecordException;
import exception.rule.InvalidOperationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import model.loan.LoanRecord;
import model.base.Material;
import model.base.Member;

public class LibraryService {
    private final LoanService loanService;
    private final Map<String, Material> materials = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, LoanRecord> loanRecords = new LinkedHashMap<>();

    public LibraryService() {
        this(new LoanService());
    }

    public LibraryService(LoanService loanService) {
        if (loanService == null) {
            throw new InvalidOperationException("LoanService cannot be null.");
        }
        this.loanService = loanService;
    }

    public void addMaterial(Material material) {
        if (material == null) {
            throw new InvalidOperationException("Material cannot be null.");
        }
        if (materials.containsKey(material.getId())) {
            throw new InvalidOperationException("Material already exists with ID: " + material.getId());
        }
        materials.put(material.getId(), material);
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new InvalidOperationException("Member cannot be null.");
        }
        if (members.containsKey(member.getId())) {
            throw new InvalidOperationException("Member already exists with ID: " + member.getId());
        }
        members.put(member.getId(), member);
    }

    public LoanRecord borrowMaterial(String loanId, String memberId, String materialId, LocalDate loanDate) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        if (loanRecords.containsKey(loanId.trim())) {
            throw new InvalidOperationException("Loan record already exists with ID: " + loanId.trim());
        }

        Member member = requireMember(memberId);
        Material material = requireMaterial(materialId);

        LoanRecord record = loanService.borrowMaterial(loanId, member, material, loanDate);
        loanRecords.put(record.getId(), record);
        return record;
    }

    public BigDecimal returnMaterial(String loanId, LocalDate returnDate) {
        LoanRecord record = requireLoanRecord(loanId);
        Member member = requireMember(record.getMemberId());
        Material material = requireMaterial(record.getMaterialId());

        return loanService.returnMaterial(record, member, material, returnDate);
    }

    public BigDecimal calculateLateFee(String loanId, LocalDate referenceDate) {
        LoanRecord record = requireLoanRecord(loanId);
        Member member = requireMember(record.getMemberId());
        Material material = requireMaterial(record.getMaterialId());

        return loanService.calculateLateFee(record, member, material, referenceDate);
    }

    public void payPenalty(String memberId, BigDecimal amount) {
        Member member = requireMember(memberId);
        loanService.payPenalty(member, amount);
    }

    public Material findMaterial(String materialId) {
        return requireMaterial(materialId);
    }

    public Member findMember(String memberId) {
        return requireMember(memberId);
    }

    public LoanRecord findLoanRecord(String loanId) {
        return requireLoanRecord(loanId);
    }

    public Map<String, Material> getAllMaterials() {
        return Collections.unmodifiableMap(materials);
    }

    public Map<String, Member> getAllMembers() {
        return Collections.unmodifiableMap(members);
    }

    public Map<String, LoanRecord> getAllLoanRecords() {
        return Collections.unmodifiableMap(loanRecords);
    }

    private Material requireMaterial(String materialId) {
        if (materialId == null || materialId.isBlank()) {
            throw new InvalidOperationException("Material ID cannot be null or blank.");
        }
        Material material = materials.get(materialId.trim());
        if (Objects.isNull(material)) {
            throw new RecordException("Material not found with ID: " + materialId.trim());
        }
        return material;
    }

    private Member requireMember(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new InvalidOperationException("Member ID cannot be null or blank.");
        }
        Member member = members.get(memberId.trim());
        if (Objects.isNull(member)) {
            throw new RecordException("Member not found with ID: " + memberId.trim());
        }
        return member;
    }

    private LoanRecord requireLoanRecord(String loanId) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        LoanRecord record = loanRecords.get(loanId.trim());
        if (Objects.isNull(record)) {
            throw new RecordException("Loan record not found with ID: " + loanId.trim());
        }
        return record;
    }
}