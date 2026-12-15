export interface Reservation {
  id: number;
  offreId: number;
  nomOffre: string | null;
  userNom: string | null;
  userPrenom: string | null;
  userEmail: string | null;
  quantite: number;
  nombreChambres: number | null;
  remarque: string | null;
  montantTotal: number | null;
  currency: string | null;
  paymentRef: string | null;
  paymentStatus: string | null;
  createdAt: string | null;
}