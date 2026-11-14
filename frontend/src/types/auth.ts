
export type Role = "ADMIN" | "EDITOR" | "CUSTOMER";

export interface User {
  id?: string;
  email: string;
  role: Role;
}

export interface UserCreation extends User {
    password: string
}
