package com.balarama.app.service.implementation;

import com.balarama.app.dto.request.PincodeMasterRequest;
import com.balarama.app.dto.response.PincodeMasterResponse;
import com.balarama.app.model.PincodeMaster;
import com.balarama.app.repository.PincodeMasterRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PincodeMasterService {
    private final PincodeMasterRepository repository;

    @Transactional
    public PincodeMasterResponse create(PincodeMasterRequest request) {
        PincodeMaster master = new PincodeMaster();
        applyRequest(master, request);
        return toResponse(repository.save(master));
    }

    @Transactional(readOnly = true)
    public List<PincodeMasterResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PincodeMasterResponse findById(Long id) {
        return toResponse(getById(id));
    }

    @Transactional
    public PincodeMasterResponse update(Long id, PincodeMasterRequest request) {
        PincodeMaster master = getById(id);
        applyRequest(master, request);
        return toResponse(repository.save(master));
    }

    @Transactional
    public void delete(Long id) {
        PincodeMaster master = getById(id);
        repository.delete(master);
    }

    @Transactional(readOnly = true)
    public PincodeMaster getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pincode master not found for id: " + id));
    }

    private void applyRequest(PincodeMaster master, PincodeMasterRequest request) {
        master.setPincode(request.getPincode());
        master.setDistrict(request.getDistrict());
        master.setState(request.getState());
        master.getAreas().clear();
        master.getAreas().addAll(request.getAreas());
    }

    private PincodeMasterResponse toResponse(PincodeMaster master) {
        return PincodeMasterResponse.builder()
                .id(master.getId())
                .pincode(master.getPincode())
                .district(master.getDistrict())
                .state(master.getState())
                .areas(master.getAreas())
                .build();
    }
}
