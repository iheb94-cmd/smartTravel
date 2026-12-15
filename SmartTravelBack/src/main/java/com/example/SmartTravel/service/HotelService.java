package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.HotelDto;
import com.example.SmartTravel.entity.Hotel;
import com.example.SmartTravel.entity.User;
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.exception.NotFoundException;
import com.example.SmartTravel.mapper.HotelMapper;
import com.example.SmartTravel.repository.HotelRepository;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final OffreRepository offreRepository;

    // Afficher tous les hôtels ou rechercher
    @Transactional(readOnly = true)
    public List<HotelDto> findAll(String q) {

        List<Hotel> hotels = (q == null || q.isBlank())
                ? hotelRepository.findAll(Sort.by("nom"))
                : hotelRepository.search(q.trim());

        return hotels.stream()
                .map(HotelMapper::toDto)
                .toList();
    }

    // Afficher un hôtel par son ID
    @Transactional(readOnly = true)
    public HotelDto findById(Long id) {
        return HotelMapper.toDto(getOrThrow(id));
    }

    // Ajouter un hôtel
    @Transactional
    public HotelDto create(HotelDto dto, String agentEmail) {

        User agent = userRepository.findByEmail(agentEmail)
                .orElseThrow(() ->
                        new NotFoundException("Agent introuvable"));

        Hotel hotel = new Hotel();

        HotelMapper.copyToEntity(dto, hotel);

        // Associer l'hôtel à l'agent connecté
        hotel.setAgent(agent);

        return HotelMapper.toDto(
                hotelRepository.save(hotel)
        );
    }

    // Modifier un hôtel
    @Transactional
    public HotelDto update(Long id, HotelDto dto) {

        Hotel hotel = getOrThrow(id);

        HotelMapper.copyToEntity(dto, hotel);

        // L'agent d'origine reste inchangé

        Hotel saved = hotelRepository.saveAndFlush(hotel);

        if (saved.getStatut() != StatutOffre.DISPONIBLE) {
            offreRepository.updateStatutByHotel(saved.getIdHotel(), saved.getStatut());
        }

        offreRepository.reopenByHotel(saved.getIdHotel());

        return HotelMapper.toDto(saved);
    }

    // Supprimer un hôtel
    @Transactional
    public void delete(Long id) {
        Hotel hotel = getOrThrow(id);

        if (offreRepository.existsByHotel_IdHotel(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cet hôtel est utilisé par une ou plusieurs offres. Supprimez d'abord ces offres.");
        }

        hotelRepository.delete(hotel);
    }

    // Vérifier l'existence de l'hôtel
    private Hotel getOrThrow(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Hôtel introuvable"));
    }

    @Transactional(readOnly = true)
    public HotelDto getByIdPublic(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hôtel introuvable"));
        return HotelMapper.toDto(hotel);
    }
}