export interface Algorithm {
  id: number; code: string; displayName: string; family: string; mathBasis: string;
  nistStandard: string; standardStatus: string; securityLevel: number;
  publicKeyBytes: number; artifactBytes: number; opsPerSecond: number; longTermValidity: number;
}

export interface AuthResponse {
  accessToken: string; tokenType: string; expiresInSeconds: number;
  username: string; roles: string[];
}

export interface IndustryProfile {
  id: number; name: string; sector: string;
  weightSecurity: number; weightSpeed: number; weightSize: number; weightLongevity: number;
  regulatoryNotes?: string; createdAt: string;
}

export interface RankedAlgorithm { code: string; score: number; rank: number; }
export interface CriterionContribution { criterion: string; weight: number; contribution: number; }

export interface Recommendation {
  id: number; profileId: number; recommendedAlgorithm: string;
  approximationRatio: number; solver: string;
  ranking: RankedAlgorithm[]; explanation: CriterionContribution[]; createdAt: string;
}
