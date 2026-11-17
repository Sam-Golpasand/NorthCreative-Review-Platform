export type Project = {
  id: string;
  title: string;
  latestVersion: number | null;
};

export type VersionSummary = {
  id: string;
  versionNo: number;
  uploaderId: string;
  createdAt: string;
};
