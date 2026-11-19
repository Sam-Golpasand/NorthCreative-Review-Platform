import { Download } from 'lucide-react'
import { useState } from 'react'

import { fetchProjectMarkers } from '@/api/project'

type FakeVideoProps = {
    projectId: string
    versionNo: number
}

export default function FakeVideo({ projectId, versionNo }: FakeVideoProps) {
    const [exporting, setExporting] = useState(false)

    async function handleExportMarkers() {
        try {
            setExporting(true)

            const blob = await fetchProjectMarkers(projectId, versionNo)

            const url = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.setAttribute("download", `markers-v${versionNo}.fcpxml`)
            document.body.append(link)
            link.click()
            link.remove()
            window.URL.revokeObjectURL(url)
        } catch (err) {
            console.error("Failed to export markers:", err)
        } finally {
            setExporting(false)
        }
    }

    return (
        <>
            {/* Video placeholder */}
            <div className="relative aspect-video overflow-hidden rounded-xl bg-linear-to-br from-brand-thumb-a to-brand-thumb-b">

                {/* Play icon */}
                <div className="absolute inset-0 flex items-center justify-center">
                    <div className="flex size-16 items-center justify-center rounded-full bg-brand-accent shadow-lg">
                        <span className="ml-1 text-2xl text-brand">▶</span>
                    </div>
                </div>

                {/* Fake video controls */}
                <div className="absolute bottom-0 w-full bg-brand p-4">
                    <div className="h-1 w-full rounded-full bg-white/30">
                        <div className="h-full w-1/3 rounded-full bg-brand-accent" />
                    </div>

                    <p className="mt-3 text-xs text-white">
                        ▶ 01:15 / 03:45
                    </p>
                </div>

            </div>

            {/* About video */}
            <div className="rounded-xl border bg-white p-5">
                <h2 className="text-sm font-semibold text-brand">
                    About this video
                </h2>

                <p className="mt-2 text-sm text-brand-muted">
                    Main brand film · 03:45 · Version {versionNo}
                </p>
            </div>

            {/* Export video */}
            <div className="flex justify-end">
                <button
                    type="button"
                    disabled={exporting}
                    onClick={handleExportMarkers}
                    className="inline-flex items-center gap-2 rounded-lg bg-[#191919] px-5 py-3 text-sm font-semibold text-[#F3DDAA] transition-colors hover:bg-[#303030] disabled:opacity-50"
                >
                    <Download className="size-4" />
                    {exporting ? "Exporting…" : "Export Markers"}
                </button>
            </div>
        </>
    )

}
