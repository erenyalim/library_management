package model;

import exception.record.RecordException;
import exception.rule.InvalidOperationException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import model.base.Material;
import model.base.Member;
import model.loan.LoanRecord;

public class Library {
    private final Map<String, Material> materials = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, LoanRecord> loanRecords = new LinkedHashMap<>();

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

    public void addLoanRecord(LoanRecord loanRecord) {
        if (loanRecord == null) {
            throw new InvalidOperationException("Loan record cannot be null.");
        }
        if (loanRecords.containsKey(loanRecord.getId())) {
            throw new InvalidOperationException("Loan record already exists with ID: " + loanRecord.getId());
        }
        loanRecords.put(loanRecord.getId(), loanRecord);
    }

    public Material findMaterial(String materialId) {
        if (materialId == null || materialId.isBlank()) {
            throw new InvalidOperationException("Material ID cannot be null or blank.");
        }
        Material material = materials.get(materialId.trim());
        if (material == null) {
            throw new RecordException("Material not found with ID: " + materialId.trim());
        }
        return material;
    }

    public Member findMember(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new InvalidOperationException("Member ID cannot be null or blank.");
        }
        Member member = members.get(memberId.trim());
        if (member == null) {
            throw new RecordException("Member not found with ID: " + memberId.trim());
        }
        return member;
    }

    public LoanRecord findLoanRecord(String loanId) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        LoanRecord loanRecord = loanRecords.get(loanId.trim());
        if (loanRecord == null) {
            throw new RecordException("Loan record not found with ID: " + loanId.trim());
        }
        return loanRecord;
    }

    public boolean hasLoanRecord(String loanId) {
        if (loanId == null || loanId.isBlank()) {
            throw new InvalidOperationException("Loan ID cannot be null or blank.");
        }
        return loanRecords.containsKey(loanId.trim());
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
}
