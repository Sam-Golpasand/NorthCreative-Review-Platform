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

export type ProjectMember = {
  id: string
  email: string
  role: "CUSTOMER" | "EDITOR"
}

export type ProjectViewProps = Project & {
  members: ProjectMember[];
  currentUserEmail: string;
}