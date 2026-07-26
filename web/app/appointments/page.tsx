import { DashboardShell } from "@/components/layout/dashboard-shell";
import { PageHeader } from "@/components/layout/page-header";
import { ProtectedDataTable } from "@/components/tables/protected-data-table";
import { fetchProtectedRows } from "@/lib/supabase/protected-data";

type AppointmentRow = {
  id: string;
  appointment_number: string;
  appointment_date: string;
  start_time: string;
  status: string;
  updated_at: string;
};

export default async function AppointmentsPage() {
  const appointments = await fetchProtectedRows<AppointmentRow>(
    "appointments",
    "id,appointment_number,appointment_date,start_time,status,updated_at"
  );

  return (
    <DashboardShell>
      <PageHeader eyebrow="Appointments" title="Calendar and list foundation" description="Date-filtered appointment visibility for owners and managers." />
      <ProtectedDataTable
        result={appointments}
        columns={[
          { label: "Appointment", value: "appointment_number" },
          { label: "Date", value: "appointment_date" },
          { label: "Start", value: "start_time" },
          { label: "Status", value: "status" }
        ]}
      />
    </DashboardShell>
  );
}
