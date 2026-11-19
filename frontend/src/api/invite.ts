import { api } from "@/api/client";
import type { Invite } from "@/types/invite";

export async function createInvite(projectId: string, maxUses: number): Promise<string> {

    const invite = {
        projectId: projectId,
        maxUses: maxUses,
        currentUses: 0
    }

    const { data } = await api.post<string>("/invite_links/create", invite)

    return data;
}

export async function getInvite(inviteId: string): Promise<Invite> {
    const { data } = await api.get<Invite>(`/invite_links/${inviteId}`)
    return data;
}

export async function acceptInvite(inviteId: string): Promise<void> {
    await api.post(`/invite_links/${inviteId}/accept`)
}
