CREATE OR REPLACE FUNCTION public.get_contract_performance_report_combined(
    p_contract_ids bigint[] DEFAULT NULL::bigint[],
    p_employer_ids bigint[] DEFAULT NULL::bigint[],
    p_contractor_ids bigint[] DEFAULT NULL::bigint[],
    p_user_ids bigint[] DEFAULT NULL::bigint[],
    p_supervisor_ids bigint[] DEFAULT NULL::bigint[],
    p_from_date bigint DEFAULT NULL::bigint,
    p_to_date bigint DEFAULT NULL::bigint,
    p_five_year_plan_ids bigint[] DEFAULT NULL::bigint[],
    p_annual_plan_ids bigint[] DEFAULT NULL::bigint[],
    p_contract_type_ids bigint[] DEFAULT NULL::bigint[],
    p_out_source_types text[] DEFAULT NULL::text[],
    p_date_from bigint DEFAULT NULL::bigint,
    p_date_to bigint DEFAULT NULL::bigint,
    p_date_now bigint DEFAULT NULL::bigint,
    jyearfrom bigint DEFAULT NULL::bigint,
    jmonthfrom bigint DEFAULT NULL::bigint,
    jyearto bigint DEFAULT NULL::bigint,
    jmonthto bigint DEFAULT NULL::bigint,
    jyearnow bigint DEFAULT NULL::bigint,
    jmonthnow bigint DEFAULT NULL::bigint,
    p_contract_statuses text[] DEFAULT NULL::text[],
    p_min_contract_price numeric DEFAULT NULL::numeric,
    p_max_contract_price numeric DEFAULT NULL::numeric,
    p_min_allocated_budget numeric DEFAULT NULL::numeric,
    p_max_allocated_budget numeric DEFAULT NULL::numeric,
    p_min_cost numeric DEFAULT NULL::numeric,
    p_max_cost numeric DEFAULT NULL::numeric,
    p_min_cpi numeric DEFAULT NULL::numeric,
    p_max_cpi numeric DEFAULT NULL::numeric,
    p_min_spi numeric DEFAULT NULL::numeric,
    p_max_spi numeric DEFAULT NULL::numeric,
    p_min_cv numeric DEFAULT NULL::numeric,
    p_max_cv numeric DEFAULT NULL::numeric,
    p_min_sv numeric DEFAULT NULL::numeric,
    p_max_sv numeric DEFAULT NULL::numeric,
    p_min_actual_hours numeric DEFAULT NULL::numeric,
    p_max_actual_hours numeric DEFAULT NULL::numeric,
    p_min_estimated_hours numeric DEFAULT NULL::numeric,
    p_max_estimated_hours numeric DEFAULT NULL::numeric)
    RETURNS TABLE(
        contract_id numeric, 
        contract_title character varying,
        total_budget bigint, 
        start_date numeric, 
        end_date numeric,
        sum_allocated_budget numeric, 
        sum_actual_cost numeric,
        total_hours_worked numeric, 
        sum_program_progress numeric,
        sum_reported_progress numeric, 
        sum_verified_progress numeric, 
        sum_earned_value numeric, 
        sum_present_value numeric, 
        cpi numeric, 
        spi numeric, 
        cv numeric, 
        sv numeric, 
        labor_cost numeric, 
        equipment_cost numeric, 
        outsourcing_cost numeric, 
        overhead_cost numeric, 
        labor_budget numeric, 
        equipment_budget numeric, 
        outsourcing_budget numeric, 
        overhead_budget numeric, 
        project_month_count numeric, 
        elapsed_month_count numeric, 
        bac numeric, 
        eac numeric, 
        etc numeric, 
        vac numeric, 
        tcpi numeric,
        annual_plan_name character varying,
        five_year_plan_name character varying,
        out_source character varying,
        contract_type_title character varying,
        estimated_labor_hours numeric,
        contractor_name character varying,
        employer_name character varying,
        supervisor_name character varying,
        user_name character varying
    ) 
    LANGUAGE 'plpgsql'
    COST 100
    VOLATILE PARALLEL UNSAFE
    ROWS 1000000
AS $BODY$
DECLARE
filtered_contracts bigint[];
BEGIN
    p_contract_ids := CASE WHEN array_length(p_contract_ids, 1) = 0 THEN NULL ELSE p_contract_ids END;
    p_employer_ids := CASE WHEN array_length(p_employer_ids, 1) = 0 THEN NULL ELSE p_employer_ids END;
    p_contractor_ids := CASE WHEN array_length(p_contractor_ids, 1) = 0 THEN NULL ELSE p_contractor_ids END;
    p_user_ids := CASE WHEN array_length(p_user_ids, 1) = 0 THEN NULL ELSE p_user_ids END;
    p_supervisor_ids := CASE WHEN array_length(p_supervisor_ids, 1) = 0 THEN NULL ELSE p_supervisor_ids END;
    p_five_year_plan_ids := CASE WHEN array_length(p_five_year_plan_ids, 1) = 0 THEN NULL ELSE p_five_year_plan_ids END;
    p_annual_plan_ids := CASE WHEN array_length(p_annual_plan_ids, 1) = 0 THEN NULL ELSE p_annual_plan_ids END;
    p_contract_type_ids := CASE WHEN array_length(p_contract_type_ids, 1) = 0 THEN NULL ELSE p_contract_type_ids END;
    p_out_source_types := CASE WHEN array_length(p_out_source_types, 1) = 0 THEN NULL ELSE p_out_source_types END;
    p_contract_statuses := CASE WHEN array_length(p_contract_statuses, 1) = 0 THEN NULL ELSE p_contract_statuses END;
    
    -- فیلتر کردن قراردادها بر اساس معیارهای ورودی
SELECT ARRAY_AGG(DISTINCT c.id::bigint)
INTO filtered_contracts
FROM public.contract c
         LEFT JOIN public.contract_metadata cmd ON c.id = cmd.contract_id
         LEFT JOIN public.contract_type ct ON cmd.contract_type_id = ct.id
         LEFT JOIN public.third_party emp ON c.employer_id = emp.id
         LEFT JOIN public.third_party con ON c.contractor_id = con.id
         LEFT JOIN public.supervisor s ON c.supervisor_id = s.id
         LEFT JOIN public.third_party u ON c.user_id = u.id
WHERE
    (p_contract_ids IS NULL OR c.id = ANY(p_contract_ids))
  AND (p_employer_ids IS NULL OR c.employer_id = ANY(p_employer_ids))
  AND (p_contractor_ids IS NULL OR c.contractor_id = ANY(p_contractor_ids))
  AND (p_user_ids IS NULL OR c.user_id = ANY(p_user_ids))
  AND (p_supervisor_ids IS NULL OR c.supervisor_id = ANY(p_supervisor_ids))
  AND (p_from_date IS NULL OR c.start_date >= p_from_date)
  AND (p_to_date IS NULL OR c.end_date <= p_to_date)
  AND (p_five_year_plan_ids IS NULL OR cmd.five_year_plan_id = ANY(p_five_year_plan_ids))
  AND (p_annual_plan_ids IS NULL OR cmd.annual_plan_id = ANY(p_annual_plan_ids))
  AND (p_contract_type_ids IS NULL OR cmd.contract_type_id = ANY(p_contract_type_ids))
  AND (p_out_source_types IS NULL OR cmd.out_source = ANY(p_out_source_types));

filtered_contracts := COALESCE(filtered_contracts, ARRAY[]::bigint[]);

    -- تولید گزارش عملکرد برای قراردادهای فیلتر شده
RETURN QUERY
    WITH budget_stats AS (
        SELECT 
            ba.contract_id,
            SUM(ba.allocated_budget) AS total_allocated_budget
        FROM public.budget_allocation ba
        WHERE 
            (p_date_from IS NULL OR ba.last_updated >= p_date_from)
            AND (p_date_to IS NULL OR ba.last_updated <= p_date_to)
            AND ba.contract_id = ANY(filtered_contracts)
        GROUP BY ba.contract_id
    ),
    contract_meta_data AS (
        SELECT 
            cmd.contract_id,
            cmd.out_source,
            ct.title as contract_type_title,
            cmd.annual_plan_name,
            cmd.five_year_plan_name
        FROM public.contract_metadata cmd
        LEFT JOIN public.contract_type ct ON cmd.contract_type_id = ct.id
        WHERE cmd.contract_id = ANY(filtered_contracts)
    ),
    contract_phase_budget_stats AS (
        SELECT 
            cp.contract_id,
            SUM(COALESCE(cp.labor_budget, 0)) AS labor_budget,
            SUM(COALESCE(cp.equipment_budget, 0)) AS equipment_budget,
            SUM(COALESCE(cp.outsourcing_budget, 0)) AS outsourcing_budget,
            SUM(COALESCE(cp.overhead_budget, 0)) AS overhead_budget,
            SUM(COALESCE(cp.total_labor_hours, 0)) AS estimated_labor_hours
        FROM public.contract_phase cp
        WHERE cp.contract_id = ANY(filtered_contracts)
        GROUP BY cp.contract_id
    ),
    cost_stats AS (
        SELECT 
            ci.contract_id,
            SUM(ci.total_amount) AS total_cost,
            SUM(CASE WHEN ci.cost_type = 'HUMAN_RESOURCES' THEN ci.total_amount ELSE 0 END) AS labor_cost,
            SUM(CASE WHEN ci.cost_type = 'EQUIPMENT' THEN ci.total_amount ELSE 0 END) AS equipment_cost,
            SUM(CASE WHEN ci.cost_type = 'OUTSOURCING' THEN ci.total_amount ELSE 0 END) AS outsourcing_cost,
            SUM(CASE WHEN ci.cost_type = 'OVERHEAD' THEN ci.total_amount ELSE 0 END) AS overhead_cost
        FROM public.cost_item ci
        WHERE 
            (p_date_from IS NULL OR ci.cost_date >= p_date_from)
            AND (p_date_to IS NULL OR ci.cost_date <= p_date_to)
            AND ci.contract_id = ANY(filtered_contracts)
        GROUP BY ci.contract_id
    ),
    work_time_stats AS (
        SELECT 
            wte.contract_id,
            SUM(wte.hours_worked) AS total_hours_worked
        FROM public.work_time_entry wte
        WHERE 
            (p_date_from IS NULL OR wte.entry_date >= p_date_from)
            AND (p_date_to IS NULL OR wte.entry_date <= p_date_to)
            AND wte.contract_id = ANY(filtered_contracts)
        GROUP BY wte.contract_id
    ),
    progress_base AS (
        SELECT 
            mpp.contract_id,
            mpp.program_progress,
            mpp.reported_progress,
            mpp.verified_progress,
            mpp.year,
            mpp.month
        FROM public.monthly_phase_progress mpp
        WHERE 
            mpp.contract_id = ANY(filtered_contracts)
            AND (jyearfrom IS NULL OR mpp.year > jyearfrom OR (mpp.year = jyearfrom AND (jmonthfrom IS NULL OR mpp.month >= jmonthfrom)))
            AND (jyearto IS NULL OR mpp.year < jyearto OR (mpp.year = jyearto AND (jmonthto IS NULL OR mpp.month <= jmonthto)))
            AND (jyearnow IS NULL OR mpp.year = jyearnow)
            AND (jmonthnow IS NULL OR mpp.month = jmonthnow)
    ),
    verified_progress_stats AS (
        SELECT 
            pb.contract_id,
            SUM(pb.verified_progress) AS sum_verified_progress
        FROM progress_base pb
        WHERE pb.verified_progress IS NOT NULL
        GROUP BY pb.contract_id
    ),
    reported_progress_stats AS (
        SELECT 
            pb.contract_id,
            SUM(pb.reported_progress) AS sum_reported_progress
        FROM progress_base pb
        WHERE pb.reported_progress IS NOT NULL
        GROUP BY pb.contract_id
    ),
    program_progress_stats AS (
        SELECT 
            pb.contract_id,
            SUM(pb.program_progress) AS sum_program_progress
        FROM progress_base pb
        WHERE pb.program_progress IS NOT NULL
        GROUP BY pb.contract_id
    ),
    contract_data AS (
        SELECT 
            c.id,
            c.title,
            c.total_budget,
            c.start_date,
            c.end_date,
            c.status,
            con.name as contractor_name,
            emp.name as employer_name,
            s.name as supervisor_name,
            u.name as user_name,
            cmd.annual_plan_name,
            cmd.five_year_plan_name,
            cmd.out_source,
            cmd.contract_type_title,
            cpb.estimated_labor_hours::numeric,
            CASE 
                WHEN c.start_date IS NOT NULL AND c.end_date IS NOT NULL THEN
                    CEILING((c.end_date - c.start_date) / (1000 * 60 * 60 * 24 * 30.0))::numeric
                ELSE 0 
            END AS project_month_count,
            CASE 
                WHEN c.start_date IS NOT NULL AND p_date_now IS NOT NULL THEN
                    GREATEST(0, CEILING((p_date_now - c.start_date) / (1000 * 60 * 60 * 24 * 30.0))::numeric)
                WHEN c.start_date IS NOT NULL THEN
                    GREATEST(0, CEILING((EXTRACT(EPOCH FROM CURRENT_TIMESTAMP) * 1000 - c.start_date) / (1000 * 60 * 60 * 24 * 30.0))::numeric)
                ELSE 0 
            END AS elapsed_month_count,
            COALESCE(bs.total_allocated_budget, 0) AS allocated_budget,
            COALESCE(cs.total_cost, 0) AS actual_cost,
            COALESCE(cs.labor_cost, 0) AS labor_cost,
            COALESCE(cs.equipment_cost, 0) AS equipment_cost,
            COALESCE(cs.outsourcing_cost, 0) AS outsourcing_cost,
            COALESCE(cs.overhead_cost, 0) AS overhead_cost,
            COALESCE(cpb.labor_budget, 0) AS labor_budget,
            COALESCE(cpb.equipment_budget, 0) AS equipment_budget,
            COALESCE(cpb.outsourcing_budget, 0) AS outsourcing_budget,
            COALESCE(cpb.overhead_budget, 0) AS overhead_budget,
            COALESCE(wts.total_hours_worked, 0) AS hours_worked,
            COALESCE(pps.sum_program_progress, 0) AS program_progress,
            COALESCE(rps.sum_reported_progress, 0) AS reported_progress,
            COALESCE(vps.sum_verified_progress, 0) AS verified_progress,
            (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01) AS earned_value,
            (COALESCE(pps.sum_program_progress, 0) * c.total_budget * 0.01) AS present_value,
            (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01) - COALESCE(cs.total_cost, 0) AS cost_varient,
            (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01) - (COALESCE(pps.sum_program_progress, 0) * c.total_budget * 0.01) AS schedule_varient,
            CASE 
                WHEN COALESCE(cs.total_cost, 0) > 0 
                    THEN (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / cs.total_cost)
                ELSE 0
            END AS calculated_cpi,
            CASE 
                WHEN COALESCE(pps.sum_program_progress, 0) > 0 
                    THEN COALESCE(vps.sum_verified_progress, 0) / pps.sum_program_progress
                ELSE 0
            END AS calculated_spi,
            c.total_budget AS bac,
            CASE 
                WHEN (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0)) > 0 
                    THEN c.total_budget / (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0))
                ELSE c.total_budget
            END AS eac,
            CASE 
                WHEN (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0)) > 0 
                    THEN (c.total_budget / (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0))) - COALESCE(cs.total_cost, 0)
                ELSE c.total_budget - COALESCE(cs.total_cost, 0)
            END AS etc,
            CASE 
                WHEN (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0)) > 0 
                    THEN c.total_budget - (c.total_budget / (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01 / NULLIF(cs.total_cost, 0)))
                ELSE 0
            END AS vac,
            CASE 
                WHEN (c.total_budget - COALESCE(cs.total_cost, 0)) > 0 
                    THEN (c.total_budget - (COALESCE(vps.sum_verified_progress, 0) * c.total_budget * 0.01)) / (c.total_budget - COALESCE(cs.total_cost, 0))
                ELSE 0
            END AS tcpi
        FROM public.contract c
        LEFT JOIN budget_stats bs ON c.id = bs.contract_id
        LEFT JOIN cost_stats cs ON c.id = cs.contract_id
        LEFT JOIN work_time_stats wts ON c.id = wts.contract_id
        LEFT JOIN program_progress_stats pps ON c.id = pps.contract_id
        LEFT JOIN reported_progress_stats rps ON c.id = rps.contract_id
        LEFT JOIN verified_progress_stats vps ON c.id = vps.contract_id
        LEFT JOIN contract_phase_budget_stats cpb ON c.id = cpb.contract_id
        LEFT JOIN contract_meta_data cmd ON c.id = cmd.contract_id
        LEFT JOIN public.third_party con ON c.contractor_id = con.id
        LEFT JOIN public.third_party emp ON c.employer_id = emp.id
        LEFT JOIN public.supervisor s ON c.supervisor_id = s.id
        LEFT JOIN public.third_party u ON c.user_id = u.id
        WHERE c.id = ANY(filtered_contracts)
    )
SELECT
    cd.id::numeric,
        cd.title::character varying,
        cd.total_budget::bigint,
        cd.start_date::numeric,
        cd.end_date::numeric,
        cd.allocated_budget::numeric,
        cd.actual_cost::numeric,
        cd.hours_worked::numeric,
        cd.program_progress::numeric,
        cd.reported_progress::numeric,
        cd.verified_progress::numeric,
        cd.earned_value::numeric,
        cd.present_value::numeric,
        cd.calculated_cpi::numeric,
        cd.calculated_spi::numeric,
        cd.cost_varient::numeric,
        cd.schedule_varient::numeric,
        cd.labor_cost::numeric,
        cd.equipment_cost::numeric,
        cd.outsourcing_cost::numeric,
        cd.overhead_cost::numeric,
        cd.labor_budget::numeric,
        cd.equipment_budget::numeric,
        cd.outsourcing_budget::numeric,
        cd.overhead_budget::numeric,
        cd.project_month_count::numeric,
        cd.elapsed_month_count::numeric,
        cd.bac::numeric,
        cd.eac::numeric,
        cd.etc::numeric,
        cd.vac::numeric,
        cd.tcpi::numeric,
        cd.annual_plan_name::character varying,
        cd.five_year_plan_name::character varying,
        cd.out_source::character varying,
        cd.contract_type_title::character varying,
        cd.estimated_labor_hours::numeric,
        cd.contractor_name::character varying,
        cd.employer_name::character varying,
        cd.supervisor_name::character varying,
        cd.user_name::character varying
FROM contract_data cd
WHERE
    (p_contract_statuses IS NULL OR cd.status = ANY(p_contract_statuses))
  AND (p_min_contract_price IS NULL OR cd.total_budget >= p_min_contract_price)
  AND (p_max_contract_price IS NULL OR cd.total_budget <= p_max_contract_price)
  AND (p_min_allocated_budget IS NULL OR cd.allocated_budget >= p_min_allocated_budget)
  AND (p_max_allocated_budget IS NULL OR cd.allocated_budget <= p_max_allocated_budget)
  AND (p_min_cost IS NULL OR cd.actual_cost >= p_min_cost)
  AND (p_max_cost IS NULL OR cd.actual_cost <= p_max_cost)
  AND (p_min_cpi IS NULL OR cd.calculated_cpi >= p_min_cpi)
  AND (p_max_cpi IS NULL OR cd.calculated_cpi <= p_max_cpi)
  AND (p_min_spi IS NULL OR cd.calculated_spi >= p_min_spi)
  AND (p_max_spi IS NULL OR cd.calculated_spi <= p_max_spi)
  AND (p_min_cv IS NULL OR cd.cost_varient >= p_min_cv)
  AND (p_max_cv IS NULL OR cd.cost_varient <= p_max_cv)
  AND (p_min_sv IS NULL OR cd.schedule_varient >= p_min_sv)
  AND (p_max_sv IS NULL OR cd.schedule_varient <= p_max_sv)
  AND (p_min_actual_hours IS NULL OR cd.hours_worked >= p_min_actual_hours)
  AND (p_max_actual_hours IS NULL OR cd.hours_worked <= p_max_actual_hours)
  AND (p_min_estimated_hours IS NULL OR cd.hours_worked >= p_min_estimated_hours)
  AND (p_max_estimated_hours IS NULL OR cd.hours_worked <= p_max_estimated_hours)
ORDER BY cd.id;
END;
$BODY$;