package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.VolDto;
import com.example.SmartTravel.entity.User;
import com.example.SmartTravel.entity.Vol;
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.exception.NotFoundException;
import com.example.SmartTravel.mapper.VolMapper;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.UserRepository;
import com.example.SmartTravel.repository.VolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VolService {

    private final VolRepository volRepository;
    private final UserRepository userRepository;
    private final OffreRepository offreRepository;

    @Transactional(readOnly = true)
    public List<VolDto> findAll(String q) {
        List<Vol> vols = (q == null || q.isBlank())
                ? volRepository.findAll(Sort.by("dateDepart"))
                : volRepository.search(q.trim());
        return vols.stream().map(VolMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public VolDto findById(Long id) {
        return VolMapper.toDto(getOrThrow(id));
    }

    @Transactional
    public VolDto create(VolDto dto, String agentEmail) {
        validate(dto);
        applyZeroPlacesRule(dto);
        User agent = userRepository.findByEmail(agentEmail)
                .orElseThrow(() -> new NotFoundException("Agent introuvable"));
        Vol vol = new Vol();
        VolMapper.copyToEntity(dto, vol);
        vol.setAgent(agent);
        return VolMapper.toDto(volRepository.save(vol));
    }

    @Transactional
    public VolDto update(Long id, VolDto dto) {
        validate(dto);
        applyZeroPlacesRule(dto);
        Vol vol = getOrThrow(id);
        VolMapper.copyToEntity(dto, vol);
        Vol saved = volRepository.saveAndFlush(vol);

        // Vol non disponible => offres DISPONIBLE liées changent aussi
        if (saved.getStatut() != StatutOffre.DISPONIBLE) {
            offreRepository.updateStatutByVol(saved.getIdVol(), saved.getStatut());
        }

        // Plafonnement des places, puis COMPLET si une offre tombe à 0
        if (saved.getNombrePlaces() != null) {
            offreRepository.capPlacesByVol(saved.getIdVol(), saved.getNombrePlaces());
            offreRepository.markCompletByVol(saved.getIdVol());
        }

        // Réouverture : COMPLET -> DISPONIBLE si places > 0 et vol/hôtel/circuit DISPONIBLE
        offreRepository.reopenByVol(saved.getIdVol());

        return VolMapper.toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Vol vol = getOrThrow(id);
        if (offreRepository.existsByVol_IdVol(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce vol est utilisé par une ou plusieurs offres. Supprimez d'abord ces offres.");
        }
        volRepository.delete(vol);
    }

    private Vol getOrThrow(Long id) {
        return volRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vol introuvable"));
    }

    // 0 place => COMPLET (sauf si annulé)
    private void applyZeroPlacesRule(VolDto dto) {
        if (dto.getNombrePlaces() != null && dto.getNombrePlaces() <= 0
                && dto.getStatut() == StatutOffre.DISPONIBLE) {
            dto.setStatut(StatutOffre.COMPLET);
        }
    }

    private void validate(VolDto dto) {
        if (dto.getStatut() == StatutOffre.INACTIF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Statut invalide pour un vol (disponible, complet ou annulé)");
        }
        if (dto.getVilleDepart().trim().equalsIgnoreCase(dto.getVilleArrivee().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La ville d'arrivée doit être différente de la ville de départ");
        }
        if (!dto.getDateArrivee().isAfter(dto.getDateDepart())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date d'arrivée doit être après la date de départ");
        }
    }
}