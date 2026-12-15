import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { OffreService } from './offre.service';
import { Offre } from './offre.model';

import { VolService } from '../vols/vol.service';
import { HotelService } from '../hotels/hotel.service';
import { CircuitService } from '../circuits/circuit.service';

function toDateInputValue(date: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function normalize(value: unknown): string {
  return String(value ?? '')
    .trim()
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '');
}

function offreDatesValidator(control: AbstractControl): ValidationErrors | null {
  const dateDebut = control.get('dateDebut')?.value;
  const dateFin = control.get('dateFin')?.value;

  const errors: ValidationErrors = {};

  if (dateDebut) {
    const today = toDateInputValue(new Date());
    if (String(dateDebut) < today) {
      errors['debutPasse'] = true;
    }
  }

  if (dateDebut && dateFin && String(dateFin) < String(dateDebut)) {
    errors['datesIncoherentes'] = true;
  }

  return Object.keys(errors).length ? errors : null;
}

@Component({
  selector: 'app-offre-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './offre-form.html',
  styleUrl: './offre-form.css'
})
export class OffreForm implements OnInit {

  isEdit = false;
  offreId?: number;
  loading = false;
  errorMessage = '';

  vols: any[] = [];
  hotels: any[] = [];
  circuits: any[] = [];

  offreForm: ReturnType<FormBuilder['group']>;

  constructor(
    private fb: FormBuilder,
    private offreService: OffreService,
    private volService: VolService,
    private hotelService: HotelService,
    private circuitService: CircuitService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.offreForm = this.fb.group(
      {
        nomOffre: ['', Validators.required],
        volId: [null as number | null, Validators.required],
        hotelId: [null as number | null, Validators.required],
        circuitId: [null as number | null, Validators.required],
        prixTotal: [
          null as number | null,
          [Validators.required, Validators.min(0.01)]
        ],
        dateDebut: ['', Validators.required],
        dateFin: ['', Validators.required],
        nombrePlaces: [1, [Validators.required, Validators.min(1)]],
        statut: ['DISPONIBLE', Validators.required]
      },
      { validators: [offreDatesValidator, (g) => this.placesValidator(g)] }
    );
  }

  ngOnInit(): void {
    this.loadVols();
    this.loadHotels();
    this.loadCircuits();

    this.setupCrossFiltering();

    const id = this.route.snapshot.paramMap.get('id');

    if (id) {
      this.isEdit = true;
      this.offreId = Number(id);
      this.loadOffre(this.offreId);
    }
  }

  get selectedVol(): any | undefined {
    if (!this.offreForm) return undefined;
    const id = this.offreForm.get('volId')?.value;
    return this.vols.find((v) => v.idVol === id);
  }

  get selectedHotel(): any | undefined {
    if (!this.offreForm) return undefined;
    const id = this.offreForm.get('hotelId')?.value;
    return this.hotels.find((h) => h.idHotel === id);
  }

  get selectedCircuit(): any | undefined {
    if (!this.offreForm) return undefined;
    const id = this.offreForm.get('circuitId')?.value;
    return this.circuits.find((c) => c.idCircuit === id);
  }

  get maxPlacesVol(): number | null {
    const places = this.selectedVol?.nombrePlaces;
    return typeof places === 'number' ? places : null;
  }

  private matchesVolHotel(vol: any, hotel: any): boolean {
    const destVol = normalize(vol?.villeArrivee);
    const hotelVille = normalize(hotel?.ville);
    const hotelPays = normalize(hotel?.pays);
    if (!destVol) return true;
    return (
      (!!hotelVille && (hotelVille.includes(destVol) || destVol.includes(hotelVille))) ||
      (!!hotelPays && (hotelPays.includes(destVol) || destVol.includes(hotelPays)))
    );
  }

  private matchesVolCircuit(vol: any, circuit: any): boolean {
    const destVol = normalize(vol?.villeArrivee);
    const circuitPays = normalize(circuit?.pays);
    const circuitVille = normalize(circuit?.villeDepart);
    const circuitDests = normalize(circuit?.destinations);
    if (!destVol) return true;
    return (
      (!!circuitPays && (circuitPays.includes(destVol) || destVol.includes(circuitPays))) ||
      (!!circuitVille && (circuitVille.includes(destVol) || destVol.includes(circuitVille))) ||
      (!!circuitDests && circuitDests.includes(destVol))
    );
  }

  private matchesHotelCircuit(hotel: any, circuit: any): boolean {
    const hotelPays = normalize(hotel?.pays);
    const hotelVille = normalize(hotel?.ville);
    const circuitPays = normalize(circuit?.pays);
    const circuitVille = normalize(circuit?.villeDepart);
    const circuitDests = normalize(circuit?.destinations);

    if (hotelPays && circuitPays) {
      return hotelPays === circuitPays || hotelPays.includes(circuitPays) || circuitPays.includes(hotelPays);
    }
    if (hotelVille) {
      return (
        (!!circuitVille && (circuitVille.includes(hotelVille) || hotelVille.includes(circuitVille))) ||
        (!!circuitDests && circuitDests.includes(hotelVille))
      );
    }
    return true;
  }

  // Seuls les éléments DISPONIBLE sont proposés
  // (en modification, l'élément déjà choisi reste visible même s'il n'est plus disponible)
  get filteredVols(): any[] {
    const hotel = this.selectedHotel;
    const circuit = this.selectedCircuit;
    const currentId = this.offreForm.get('volId')?.value;
    return this.vols.filter((v) => {
      if (v.statut !== 'DISPONIBLE' && v.idVol !== currentId) return false;
      if (hotel && !this.matchesVolHotel(v, hotel)) return false;
      if (circuit && !this.matchesVolCircuit(v, circuit)) return false;
      return true;
    });
  }

  get filteredHotels(): any[] {
    const vol = this.selectedVol;
    const circuit = this.selectedCircuit;
    const currentId = this.offreForm.get('hotelId')?.value;
    return this.hotels.filter((h) => {
      if (h.statut !== 'DISPONIBLE' && h.idHotel !== currentId) return false;
      if (vol && !this.matchesVolHotel(vol, h)) return false;
      if (circuit && !this.matchesHotelCircuit(h, circuit)) return false;
      return true;
    });
  }

  get filteredCircuits(): any[] {
    const vol = this.selectedVol;
    const hotel = this.selectedHotel;
    const currentId = this.offreForm.get('circuitId')?.value;
    return this.circuits.filter((c) => {
      if (c.statut !== 'DISPONIBLE' && c.idCircuit !== currentId) return false;
      if (vol && !this.matchesVolCircuit(vol, c)) return false;
      if (hotel && !this.matchesHotelCircuit(hotel, c)) return false;
      return true;
    });
  }

  private setupCrossFiltering(): void {
    this.offreForm.get('volId')?.valueChanges.subscribe(() => {
      this.offreForm.updateValueAndValidity({ emitEvent: false });

      const hotelId = this.offreForm.get('hotelId')?.value;
      if (hotelId !== null && !this.filteredHotels.some((h) => h.idHotel === hotelId)) {
        this.offreForm.patchValue({ hotelId: null }, { emitEvent: false });
      }

      const circuitId = this.offreForm.get('circuitId')?.value;
      if (circuitId !== null && !this.filteredCircuits.some((c) => c.idCircuit === circuitId)) {
        this.offreForm.patchValue({ circuitId: null }, { emitEvent: false });
      }
    });

    this.offreForm.get('hotelId')?.valueChanges.subscribe(() => {
      const volId = this.offreForm.get('volId')?.value;
      if (volId !== null && !this.filteredVols.some((v) => v.idVol === volId)) {
        this.offreForm.patchValue({ volId: null }, { emitEvent: false });
      }

      const circuitId = this.offreForm.get('circuitId')?.value;
      if (circuitId !== null && !this.filteredCircuits.some((c) => c.idCircuit === circuitId)) {
        this.offreForm.patchValue({ circuitId: null }, { emitEvent: false });
      }
    });

    this.offreForm.get('circuitId')?.valueChanges.subscribe(() => {
      const volId = this.offreForm.get('volId')?.value;
      if (volId !== null && !this.filteredVols.some((v) => v.idVol === volId)) {
        this.offreForm.patchValue({ volId: null }, { emitEvent: false });
      }

      const hotelId = this.offreForm.get('hotelId')?.value;
      if (hotelId !== null && !this.filteredHotels.some((h) => h.idHotel === hotelId)) {
        this.offreForm.patchValue({ hotelId: null }, { emitEvent: false });
      }
    });
  }

  private placesValidator(control: AbstractControl): ValidationErrors | null {
    const places = Number(control.get('nombrePlaces')?.value);
    const max = this.maxPlacesVol;
    if (max !== null && places > max) {
      return { placesDepassees: true };
    }
    return null;
  }

  loadVols(): void {
    this.volService.getAll().subscribe({
      next: (data) => {
        this.vols = data;
        this.offreForm.updateValueAndValidity({ emitEvent: false });
      },
      error: (error) => console.error('Erreur chargement vols', error)
    });
  }

  loadHotels(): void {
    this.hotelService.getAll().subscribe({
      next: (data) => (this.hotels = data),
      error: (error) => console.error('Erreur chargement hôtels', error)
    });
  }

  loadCircuits(): void {
    this.circuitService.getAll().subscribe({
      next: (data) => (this.circuits = data),
      error: (error) => console.error('Erreur chargement circuits', error)
    });
  }

  loadOffre(id: number): void {
    this.loading = true;

    this.offreService.getById(id).subscribe({
      next: (offre) => {
        this.offreForm.patchValue(
          {
            nomOffre: offre.nomOffre,
            volId: offre.volId,
            hotelId: offre.hotelId,
            circuitId: offre.circuitId,
            prixTotal: offre.prixTotal,
            dateDebut: offre.dateDebut,
            dateFin: offre.dateFin,
            nombrePlaces: offre.nombrePlaces,
            statut: offre.statut
          },
          { emitEvent: false }
        );
        this.offreForm.updateValueAndValidity({ emitEvent: false });

        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur chargement offre', error);
        this.errorMessage = 'Impossible de charger cette offre.';
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.offreForm.invalid) {
      this.offreForm.markAllAsTouched();

      if (this.offreForm.hasError('debutPasse')) {
        this.errorMessage =
          "La date de début doit être à partir d'aujourd'hui.";
      } else if (this.offreForm.hasError('datesIncoherentes')) {
        this.errorMessage =
          'Veuillez saisir des dates valides. La date de fin doit être égale ou postérieure à la date de début.';
      } else if (this.offreForm.hasError('placesDepassees')) {
        this.errorMessage = `Le nombre de places ne doit pas dépasser la capacité du vol (${this.maxPlacesVol} places).`;
      }
      return;
    }

    const formValue = this.offreForm.getRawValue();

    this.errorMessage = '';
    this.loading = true;

    const offre = formValue as Offre;

    const request = this.isEdit
      ? this.offreService.update(this.offreId!, offre)
      : this.offreService.create(offre);

    request.subscribe({
      next: () => {
        this.router.navigate(['/offres']);
      },
      error: (error) => {
        console.error('Erreur enregistrement offre', error);
        // Affiche le message renvoyé par le backend s'il existe
        this.errorMessage =
          error?.error?.message ?? 'Une erreur est survenue lors de l’enregistrement.';
        this.loading = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/offres']);
  }

}