package com.midosis.app.data

import com.midosis.app.model.AgeBracket
import com.midosis.app.model.AgeScheme
import com.midosis.app.model.CalculationMode
import com.midosis.app.model.GroupedDrugItem
import com.midosis.app.model.HistoryRecord
import com.midosis.app.model.PresentationType
import com.midosis.app.model.WeightScheme

object MedicationsRepository {

    // 36 Jarabe por peso + 11 Gotas + 18 Ampolla = 65 esquemas por peso
    val weightSchemes: List<WeightScheme> = listOf(
        // ==========================================
        // JARABE POR PESO (36 esquemas)
        // ==========================================
        WeightScheme("dex-jar-1", "Dexametasona", PresentationType.JARABE, 0.3, "mg/kg", 2.0, "mg", 5.0, "2 mg / 5 mL", "C/24 x 1-3 d", 20.0, false, "Max 20 mL", "Crup laríngeo / proceso inflamatorio agudo"),
        WeightScheme("par-jar-1", "Paracetamol", PresentationType.JARABE, 10.0, "mg/kg", 120.0, "mg", 5.0, "120 mg / 5 mL", "C/8 x 3d", 25.0, false, "Max 25 mL por toma (60 mg/kg/día)", "Fiebre y dolor leve a moderado"),
        WeightScheme("par-jar-2", "Paracetamol", PresentationType.JARABE, 15.0, "mg/kg", 160.0, "mg", 5.0, "160 mg / 5 mL", "C/6 – 8 h", 20.0, false, "Max 20 mL por toma", "Fiebre alta o analgesia pediátrica"),
        WeightScheme("ibu-jar-1", "Ibuprofeno", PresentationType.JARABE, 10.0, "mg/kg", 100.0, "mg", 5.0, "100 mg / 5 mL", "C/8 x 3d", 20.0, false, "Max 20 mL por toma · Administrar con alimentos", "Dolor inflamatorio y fiebre (> 6 meses)"),
        WeightScheme("amo-jar-1", "Amoxicilina", PresentationType.JARABE, 16.7, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/8 x 7d", 20.0, false, "Equivalente a 50 mg/kg/día dividido c/8 h", "Infecciones respiratorias y otitis media aguda"),
        WeightScheme("amo-jar-2", "Amoxicilina", PresentationType.JARABE, 45.0, "mg/kg", 500.0, "mg", 5.0, "500 mg / 5 mL", "C/12 x 7-10 d", 15.0, false, "Esquema dosis alta (90 mg/kg/día)", "Otitis media aguda resistente / neumonía"),
        WeightScheme("aci-jar-1", "Aciclovir", PresentationType.JARABE, 20.0, "mg/kg", 200.0, "mg", 5.0, "200 mg / 5 mL", "C/6 x 5d", 20.0, false, "Max 20 mL (800 mg por dosis)", "Varicela y herpes simple mucocutáneo"),
        WeightScheme("amc-jar-1", "Amoxicilina + Ác. Clavulánico", PresentationType.JARABE, 22.5, "mg/kg", 400.0, "mg", 5.0, "400 mg / 5 mL", "C/12 x 7d", 15.0, false, "Calculado en base al componente amoxicilina", "Sinusitis bacteriana, otitis recurrente"),
        WeightScheme("azi-jar-1", "Azitromicina", PresentationType.JARABE, 10.0, "mg/kg", 200.0, "mg", 5.0, "200 mg / 5 mL", "C/24 x 3-5 d", 12.5, false, "Max 12,5 mL (500 mg/día)", "Faringitis estreptocócica / neumonía atípica"),
        WeightScheme("cfd-jar-1", "Cefadroxilo", PresentationType.JARABE, 15.0, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/12 x 7d", 20.0, false, null, "Infecciones de piel y partes blandas"),
        WeightScheme("cfx-jar-1", "Cefalexina", PresentationType.JARABE, 12.5, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/6 x 7d", 15.0, false, null, "Impétigo, celulitis leve e ITU baja"),
        WeightScheme("cfi-jar-1", "Cefixima", PresentationType.JARABE, 8.0, "mg/kg", 100.0, "mg", 5.0, "100 mg / 5 mL", "C/24 x 7-10 d", 20.0, false, "Max 20 mL (400 mg/día)", "Infección urinaria febril pediátrica"),
        WeightScheme("cfu-jar-1", "Cefuroxima", PresentationType.JARABE, 15.0, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/12 x 7d", 10.0, false, null, "Otitis media aguda y sinusitis"),
        WeightScheme("cet-jar-1", "Cetirizina", PresentationType.JARABE, 0.25, "mg/kg", 5.0, "mg", 5.0, "5 mg / 5 mL", "C/24 h", 10.0, false, "Max 10 mL (10 mg/día)", "Rinitis alérgica y urticaria"),
        WeightScheme("cla-jar-1", "Claritromicina", PresentationType.JARABE, 7.5, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/12 x 7-10 d", 10.0, false, "Max 10 mL (500 mg por dosis)", "Infección respiratoria por atípicos"),
        WeightScheme("cli-jar-1", "Clindamicina", PresentationType.JARABE, 7.5, "mg/kg", 75.0, "mg", 5.0, "75 mg / 5 mL", "C/8 x 7d", 20.0, false, null, "Infecciones por S. aureus resistente / odontogénicas"),
        WeightScheme("clo-jar-1", "Cloranfenicol", PresentationType.JARABE, 12.5, "mg/kg", 125.0, "mg", 5.0, "125 mg / 5 mL", "C/6 x 7d", 20.0, false, null, "Uso restringido a indicaciones específicas"),
        WeightScheme("def-jar-1", "Deflazacort", PresentationType.JARABE, 1.0, "mg/kg", 22.75, "mg", 1.0, "22,75 mg / mL", "C/24 h", 3.0, false, null, "Procesos inflamatorios y alérgicos severos"),
        WeightScheme("des-jar-1", "Desloratadina", PresentationType.JARABE, 0.1, "mg/kg", 2.5, "mg", 5.0, "2,5 mg / 5 mL", "C/24 h", 10.0, false, null, "Rinitis alérgica y prurito"),
        WeightScheme("dim-jar-1", "Dimenhidrinato", PresentationType.JARABE, 1.25, "mg/kg", 15.0, "mg", 5.0, "15 mg / 5 mL", "C/6 – 8 h", 15.0, false, null, "Cinetosis, náuseas y vértigo"),
        WeightScheme("dom-jar-1", "Domperidona", PresentationType.JARABE, 0.25, "mg/kg", 5.0, "mg", 5.0, "5 mg / 5 mL", "C/8 h", 10.0, false, null, "Náuseas y vómitos agudos"),
        WeightScheme("eri-jar-1", "Eritromicina", PresentationType.JARABE, 10.0, "mg/kg", 200.0, "mg", 5.0, "200 mg / 5 mL", "C/6 x 7d", 12.5, false, null, "Alternativa en alergia a penicilinas"),
        WeightScheme("esp-jar-1", "Espironolactona", PresentationType.JARABE, 1.0, "mg/kg", 25.0, "mg", 5.0, "25 mg / 5 mL", "C/12 h", 10.0, false, null, "Insuficiencia cardíaca pediátrica / edema"),
        WeightScheme("fen-jar-1", "Fenitoína", PresentationType.JARABE, 2.5, "mg/kg", 125.0, "mg", 5.0, "125 mg / 5 mL", "C/12 h", 12.0, false, null, "Mantenimiento anticonvulsivo"),
        WeightScheme("flu-jar-1", "Fluconazol", PresentationType.JARABE, 6.0, "mg/kg", 50.0, "mg", 5.0, "50 mg / 5 mL", "C/24 h", 20.0, false, null, "Candidiasis orofaríngea o esofágica"),
        WeightScheme("fur-jar-1", "Furosemida", PresentationType.JARABE, 1.0, "mg/kg", 10.0, "mg", 1.0, "10 mg / mL", "C/12 – 24 h", 4.0, false, null, "Sobrecarga hídrica y edema"),
        WeightScheme("hid-jar-1", "Hidroxizina", PresentationType.JARABE, 0.5, "mg/kg", 10.0, "mg", 5.0, "10 mg / 5 mL", "C/8 h", 12.5, false, null, "Prurito intenso y dermatitis atópica"),
        WeightScheme("lev-jar-1", "Levocetirizina", PresentationType.JARABE, 0.125, "mg/kg", 2.5, "mg", 5.0, "2,5 mg / 5 mL", "C/24 h", 10.0, false, null, "Rinitis alérgica persistente"),
        WeightScheme("lor-jar-1", "Loratadina", PresentationType.JARABE, 0.2, "mg/kg", 5.0, "mg", 5.0, "5 mg / 5 mL", "C/24 h", 10.0, false, null, "Alergia estacional y urticaria"),
        WeightScheme("meb-jar-1", "Mebendazol", PresentationType.JARABE, 5.0, "mg/kg", 100.0, "mg", 5.0, "100 mg / 5 mL", "C/12 x 3d", 10.0, false, null, "Helmintiasis intestinal"),
        WeightScheme("met-jar-1", "Metronidazol", PresentationType.JARABE, 10.0, "mg/kg", 250.0, "mg", 5.0, "250 mg / 5 mL", "C/8 x 7d", 15.0, false, null, "Giardiasis y amebiasis intestinal"),
        WeightScheme("nit-jar-1", "Nitrofurantoína", PresentationType.JARABE, 1.5, "mg/kg", 25.0, "mg", 5.0, "25 mg / 5 mL", "C/6 x 7d", 20.0, false, null, "Infección urinaria no complicada"),
        WeightScheme("pre-jar-1", "Prednisolona", PresentationType.JARABE, 1.0, "mg/kg", 15.0, "mg", 5.0, "15 mg / 5 mL", "C/24 x 3-5 d", 15.0, false, "Max 15 mL (45 mg/día)", "Crisis asmática moderada y bronquiolitis"),
        WeightScheme("prn-jar-1", "Prednisona", PresentationType.JARABE, 1.0, "mg/kg", 5.0, "mg", 5.0, "5 mg / 5 mL", "C/24 x 3-5 d", 25.0, false, null, "Exacerbación asmática leve-moderada"),
        WeightScheme("sal-jar-1", "Salbutamol", PresentationType.JARABE, 0.1, "mg/kg", 2.0, "mg", 5.0, "2 mg / 5 mL", "C/8 h", 10.0, false, null, "Broncoespasmo leve"),
        WeightScheme("cot-jar-1", "Sulfametoxazol + Trimetoprim", PresentationType.JARABE, 4.0, "mg/kg", 40.0, "mg", 5.0, "200/40 mg / 5 mL", "C/12 x 5-7 d", 20.0, false, "Calculado sobre componente trimetoprim", "Infección urinaria y cutánea por SARM"),

        // ==========================================
        // GOTAS (11 esquemas)
        // ==========================================
        WeightScheme("par-got-1", "Paracetamol", PresentationType.GOTAS, 10.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/6 – 8 h", 3.0, false, "Max 3 mL por dosis (20 gotas ≈ 1 mL)", "Fiebre y dolor en lactantes"),
        WeightScheme("amb-got-1", "Ambroxol", PresentationType.GOTAS, 0.5, "mg/kg", 7.5, "mg", 1.0, "7,5 mg / mL", "C/8 – 12 h", 4.0, false, null, "Mucolítico en bronquitis aguda"),
        WeightScheme("cet-got-1", "Cetirizina", PresentationType.GOTAS, 0.25, "mg/kg", 10.0, "mg", 1.0, "10 mg / mL", "C/24 h", 1.0, false, null, "Rinitis alérgica y urticaria infantil"),
        WeightScheme("dime-got-1", "Dimetindeno", PresentationType.GOTAS, 0.05, "mg/kg", 1.0, "mg", 1.0, "1 mg / mL", "C/8 h", 2.0, false, null, "Prurito dermatológico y alergia"),
        WeightScheme("dom-got-1", "Domperidona", PresentationType.GOTAS, 0.25, "mg/kg", 10.0, "mg", 1.0, "10 mg / mL", "C/8 h", 1.0, false, null, "Reflujo y vómitos en lactantes"),
        WeightScheme("hie-got-1", "Hierro polimaltosato", PresentationType.GOTAS, 3.0, "mg/kg", 50.0, "mg", 1.0, "50 mg / mL", "C/24 h", 3.0, false, "Hierro elemental · Tratamiento anemia ferropénica", "Anemia ferropénica pediátrica"),
        WeightScheme("met-got-1", "Metamizol", PresentationType.GOTAS, 15.0, "mg/kg", 500.0, "mg", 1.0, "500 mg / mL", "C/8 h", 2.0, false, "Max 2 mL (1000 mg) · Uso bajo supervisión médica", "Fiebre refractaria y dolor agudo"),
        WeightScheme("mcl-got-1", "Metoclopramida", PresentationType.GOTAS, 0.1, "mg/kg", 2.6, "mg", 1.0, "2,6 mg / mL", "C/8 h", 3.8, false, null, "Náuseas y vómitos (> 1 año)"),
        WeightScheme("sal-got-1", "Salbutamol nebulización", PresentationType.GOTAS, 0.15, "mg/kg", 5.0, "mg", 1.0, "5 mg / mL", "C/20 min × 3 dosis", 1.0, false, "Diluir en 3 mL de NaCl 0,9% para nebulizar", "Crisis obstructiva bronquial"),
        WeightScheme("sim-got-1", "Simeticona", PresentationType.GOTAS, 2.0, "mg/kg", 80.0, "mg", 1.0, "80 mg / mL", "C/8 h", 1.5, false, null, "Cólico del lactante y meteorismo"),
        WeightScheme("tra-got-1", "Tramadol", PresentationType.GOTAS, 1.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/6 – 8 h", 1.0, true, null, "Dolor moderado a severo (uso hospitalario)"),

        // ==========================================
        // AMPOLLA (18 esquemas)
        // ==========================================
        WeightScheme("cef-amp-1", "Ceftriaxona", PresentationType.AMPOLLA, 20.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/24 h", 20.0, true, "Reconstituido 1 g en 10 mL (100 mg/mL)", "Infección bacteriana sistémica / neumonía"),
        WeightScheme("cef-amp-2", "Ceftriaxona (Meningitis)", PresentationType.AMPOLLA, 50.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/12 h", 20.0, true, "Esquema dosis meníngea (100 mg/kg/día)", "Meningitis bacteriana aguda / sepsis"),
        WeightScheme("adr-amp-1", "Adrenalina", PresentationType.AMPOLLA, 0.01, "mg/kg", 1.0, "mg", 1.0, "1 mg / mL (1:1000)", "Única · rep. 5-15 min", 0.5, false, "Vía IM cara anterolateral del muslo · Max 0,5 mL", "Anafilaxia aguda y paro cardiorrespiratorio"),
        WeightScheme("ami-amp-1", "Amikacina", PresentationType.AMPOLLA, 15.0, "mg/kg", 250.0, "mg", 1.0, "250 mg / mL", "C/24 h", 6.0, false, "Ampolla 500 mg / 2 mL · Infusión en 30-60 min", "Sepsis por bacilos Gram negativos"),
        WeightScheme("amp-amp-1", "Ampicilina", PresentationType.AMPOLLA, 50.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/6 h", 20.0, false, null, "Neumonía adquirida y sepsis neonatal"),
        WeightScheme("cfz-amp-1", "Cefazolina", PresentationType.AMPOLLA, 25.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/8 h", 20.0, false, null, "Profilaxis quirúrgica e infección cutánea"),
        WeightScheme("cft-amp-1", "Cefotaxima", PresentationType.AMPOLLA, 50.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "C/8 h", 20.0, false, null, "Sepsis neonatal e infección urinaria complicada"),
        WeightScheme("cli-amp-1", "Clindamicina IV", PresentationType.AMPOLLA, 10.0, "mg/kg", 150.0, "mg", 1.0, "150 mg / mL", "C/6 – 8 h", 6.0, false, null, "Infecciones graves por anaerobios y S. aureus"),
        WeightScheme("dex-amp-1", "Dexametasona IV/IM", PresentationType.AMPOLLA, 0.6, "mg/kg", 4.0, "mg", 1.0, "4 mg / mL", "Dosis única / C/24 h", 4.0, false, "Max 16 mg (4 mL)", "Crup severo y edema cerebral"),
        WeightScheme("dia-amp-1", "Diazepam", PresentationType.AMPOLLA, 0.3, "mg/kg", 5.0, "mg", 1.0, "5 mg / mL", "Única lenta IV", 2.0, false, "Max 10 mg (2 mL) · Administrar lento", "Estado epiléptico agudo"),
        WeightScheme("dim-amp-1", "Dimenhidrinato IV", PresentationType.AMPOLLA, 1.25, "mg/kg", 50.0, "mg", 1.0, "50 mg / mL", "C/8 h", 1.0, false, null, "Vómitos incoercibles en urgencias"),
        WeightScheme("met-amp-1", "Metamizol IV/IM", PresentationType.AMPOLLA, 20.0, "mg/kg", 500.0, "mg", 1.0, "500 mg / mL", "C/8 h", 4.0, false, "Diluir en 20-50 mL de NaCl 0,9% para IV lento", "Dolor agudo postoperatorio y fiebre alta"),
        WeightScheme("fen-amp-1", "Fenobarbital", PresentationType.AMPOLLA, 20.0, "mg/kg", 100.0, "mg", 1.0, "100 mg / mL", "Dosis de carga", 10.0, false, null, "Convulsiones neonatales y estatus epiléptico"),
        WeightScheme("fur-amp-1", "Furosemida IV", PresentationType.AMPOLLA, 1.0, "mg/kg", 10.0, "mg", 1.0, "10 mg / mL", "C/12 h", 4.0, false, null, "Edema agudo pulmonar y sobrecarga hídrica"),
        WeightScheme("gen-amp-1", "Gentamicina", PresentationType.AMPOLLA, 5.0, "mg/kg", 40.0, "mg", 1.0, "40 mg / mL", "C/24 h", 6.0, false, null, "Infección urinaria grave y sepsis"),
        WeightScheme("hid-amp-1", "Hidrocortisona", PresentationType.AMPOLLA, 5.0, "mg/kg", 50.0, "mg", 1.0, "50 mg / mL", "C/6 h", 4.0, false, null, "Crisis asmática severa e insuficiencia suprarrenal"),
        WeightScheme("mer-amp-1", "Meropenem", PresentationType.AMPOLLA, 20.0, "mg/kg", 50.0, "mg", 1.0, "50 mg / mL", "C/8 h", 20.0, false, null, "Infecciones nosocomiales multirresistentes"),
        WeightScheme("ond-amp-1", "Ondansetrón IV", PresentationType.AMPOLLA, 0.15, "mg/kg", 2.0, "mg", 1.0, "2 mg / mL", "C/8 h", 4.0, false, "Max 8 mg (4 mL) por dosis", "Vómitos persistentes por gastroenteritis")
    )

    // ==========================================
    // JARABE POR EDAD (16 esquemas)
    // ==========================================
    val ageSchemes: List<AgeScheme> = listOf(
        AgeScheme(
            id = "dextro-edad-1",
            drugName = "Dextrometorfano",
            presentationLabel = "15 mg/5 mL",
            indication = "Tos irritativa",
            mechanism = "Acción central",
            note = "No recomendado en menores de 2 años.",
            brackets = listOf(
                AgeBracket(1, 3, "2 – 3 años", "1,25 – 2,5 mg", "0,42 – 0,83 mL", "4 – 8 h", "5 – 7 días (máx. 7 d)"),
                AgeBracket(4, 6, "4 – 6 años", "2,5 – 7,5 mg", "0,83 – 2,5 mL", "4 – 8 h", "5 – 7 días (máx. 7 d)"),
                AgeBracket(7, 12, "7 – 12 años", "5 – 15 mg", "1,67 – 5,0 mL", "4 – 8 h", "5 – 7 días (máx. 7 d)"),
                AgeBracket(13, 100, "≥ 13 años", "15 – 30 mg", "5,0 – 10,0 mL", "6 – 8 h", "5 – 7 días (máx. 7 d)")
            )
        ),
        AgeScheme(
            id = "clop-edad-1",
            drugName = "Cloperastina",
            presentationLabel = "17,7 mg/5 mL",
            indication = "Tos seca no productiva",
            mechanism = "Antitusivo central y periférico",
            brackets = listOf(
                AgeBracket(1, 4, "2 – 4 años", "7,08 mg", "2,0 mL", "12 h", "5 – 7 días"),
                AgeBracket(5, 6, "5 – 6 años", "10,62 mg", "3,0 mL", "12 h", "5 – 7 días"),
                AgeBracket(7, 12, "7 – 12 años", "17,7 mg", "5,0 mL", "12 h", "5 – 7 días"),
                AgeBracket(13, 100, "≥ 13 años", "35,4 mg", "10,0 mL", "8 h", "5 – 7 días")
            )
        ),
        AgeScheme(
            id = "hed-edad-1",
            drugName = "Hedera helix",
            presentationLabel = "35 mg/5 mL",
            indication = "Tos productiva y bronquitis",
            mechanism = "Mucolítico y espasmolítico",
            brackets = listOf(
                AgeBracket(1, 5, "2 – 5 años", "17,5 mg", "2,5 mL", "12 h", "7 días"),
                AgeBracket(6, 12, "6 – 12 años", "35 mg", "5,0 mL", "12 h", "7 días"),
                AgeBracket(13, 100, "≥ 13 años", "35 – 52,5 mg", "5,0 – 7,5 mL", "8 h", "7 días")
            )
        ),
        AgeScheme(
            id = "acetil-edad-1",
            drugName = "Acetilcisteína",
            presentationLabel = "100 mg/5 mL",
            indication = "Hipersecreción bronquial viscosa",
            mechanism = "Mucolítico (ruptura de enlaces disulfuro)",
            brackets = listOf(
                AgeBracket(1, 6, "2 – 6 años", "100 mg", "5,0 mL", "8 – 12 h", "5 – 10 días"),
                AgeBracket(7, 12, "7 – 12 años", "100 – 200 mg", "5,0 – 10,0 mL", "8 h", "5 – 10 días"),
                AgeBracket(13, 100, "≥ 13 años", "200 mg", "10,0 mL", "8 h", "5 – 10 días")
            )
        ),
        AgeScheme(
            id = "acetil-edad-2",
            drugName = "Acetilcisteína (200 mg/5 mL)",
            presentationLabel = "200 mg/5 mL",
            indication = "Bronquitis crónica y secreciones espesas",
            mechanism = "Mucolítico concentrado",
            brackets = listOf(
                AgeBracket(1, 6, "2 – 6 años", "100 mg", "2,5 mL", "8 h", "5 – 10 días"),
                AgeBracket(7, 100, "≥ 7 años", "200 mg", "5,0 mL", "8 h", "5 – 10 días")
            )
        ),
        AgeScheme(
            id = "lact-edad-1",
            drugName = "Lactulosa",
            presentationLabel = "3,33 g/5 mL",
            indication = "Estreñimiento funcional",
            mechanism = "Laxante osmótico",
            brackets = listOf(
                AgeBracket(1, 6, "1 – 6 años", "3,33 – 6,67 g", "5,0 – 10,0 mL", "24 h", "Según respuesta clínica"),
                AgeBracket(7, 14, "7 – 14 años", "10 g", "15,0 mL", "24 h", "Según respuesta clínica"),
                AgeBracket(15, 100, "≥ 15 años", "10 – 20 g", "15,0 – 30,0 mL", "24 h", "Según respuesta clínica")
            )
        ),
        AgeScheme(
            id = "amb-edad-1",
            drugName = "Ambroxol (edad)",
            presentationLabel = "15 mg/5 mL",
            indication = "Secreción bronquial adherente",
            mechanism = "Mucocinético y secretagogo",
            brackets = listOf(
                AgeBracket(1, 5, "2 – 5 años", "7,5 mg", "2,5 mL", "8 h", "5 – 7 días"),
                AgeBracket(6, 12, "6 – 12 años", "15 mg", "5,0 mL", "8 – 12 h", "5 – 7 días"),
                AgeBracket(13, 100, "≥ 13 años", "30 mg", "10,0 mL", "8 h", "5 – 7 días")
            )
        ),
        AgeScheme(
            id = "bro-edad-1",
            drugName = "Bromhexina",
            presentationLabel = "4 mg/5 mL",
            indication = "Tos húmeda con flema",
            mechanism = "Mucolítico fluidificante",
            brackets = listOf(
                AgeBracket(1, 5, "2 – 5 años", "2 mg", "2,5 mL", "8 h", "5 días"),
                AgeBracket(6, 12, "6 – 12 años", "4 mg", "5,0 mL", "8 h", "5 días"),
                AgeBracket(13, 100, "≥ 13 años", "8 mg", "10,0 mL", "8 h", "5 días")
            )
        ),
        AgeScheme(
            id = "car-edad-1",
            drugName = "Carbocisteína",
            presentationLabel = "250 mg/5 mL",
            indication = "Otitis serosa y bronquitis",
            mechanism = "Muco-regulador",
            brackets = listOf(
                AgeBracket(1, 5, "2 – 5 años", "62,5 – 125 mg", "1,25 – 2,5 mL", "6 h", "7 días"),
                AgeBracket(6, 12, "6 – 12 años", "250 mg", "5,0 mL", "8 h", "7 días"),
                AgeBracket(13, 100, "≥ 13 años", "500 – 750 mg", "10,0 – 15,0 mL", "8 h", "7 días")
            )
        ),
        AgeScheme(
            id = "gua-edad-1",
            drugName = "Guaifenesina",
            presentationLabel = "100 mg/5 mL",
            indication = "Congestión bronquial leve",
            mechanism = "Expectorante",
            brackets = listOf(
                AgeBracket(1, 5, "2 – 5 años", "50 – 100 mg", "2,5 – 5,0 mL", "4 – 6 h", "5 días"),
                AgeBracket(6, 11, "6 – 11 años", "100 – 200 mg", "5,0 – 10,0 mL", "4 – 6 h", "5 días"),
                AgeBracket(12, 100, "≥ 12 años", "200 – 400 mg", "10,0 – 20,0 mL", "4 – 6 h", "5 días")
            )
        ),
        AgeScheme(
            id = "lev-edad-1",
            drugName = "Levodropropizina",
            presentationLabel = "30 mg/5 mL",
            indication = "Tos seca persistente",
            mechanism = "Antitusivo periférico",
            brackets = listOf(
                AgeBracket(1, 6, "2 – 6 años", "18 – 30 mg", "3,0 – 5,0 mL", "8 h", "7 días"),
                AgeBracket(7, 12, "7 – 12 años", "30 – 45 mg", "5,0 – 7,5 mL", "8 h", "7 días"),
                AgeBracket(13, 100, "≥ 13 años", "60 mg", "10,0 mL", "8 h", "7 días")
            )
        ),
        AgeScheme(
            id = "oxo-edad-1",
            drugName = "Oxolamina",
            presentationLabel = "50 mg/5 mL",
            indication = "Tos asociada a faringotraqueítis",
            mechanism = "Antitusivo y antiinflamatorio bronquial",
            brackets = listOf(
                AgeBracket(1, 4, "1 – 4 años", "50 mg", "5,0 mL", "4 – 6 h", "5 días"),
                AgeBracket(5, 12, "5 – 12 años", "50 – 100 mg", "5,0 – 10,0 mL", "4 – 6 h", "5 días"),
                AgeBracket(13, 100, "≥ 13 años", "100 – 150 mg", "10,0 – 15,0 mL", "4 – 6 h", "5 días")
            )
        ),
        AgeScheme(
            id = "mag-edad-1",
            drugName = "Hidróxido de aluminio y magnesio",
            presentationLabel = "200/200 mg/5 mL",
            indication = "Pirosis y gastritis aguda",
            mechanism = "Antiácido neutralizante",
            brackets = listOf(
                AgeBracket(1, 6, "2 – 6 años", "2,5 – 5 mL", "2,5 – 5,0 mL", "8 h post-comidas", "5 – 7 días"),
                AgeBracket(7, 12, "7 – 12 años", "5 – 10 mL", "5,0 – 10,0 mL", "8 h post-comidas", "5 – 7 días"),
                AgeBracket(13, 100, "≥ 13 años", "10 – 20 mL", "10,0 – 20,0 mL", "8 h post-comidas", "5 – 7 días")
            )
        ),
        AgeScheme(
            id = "zin-edad-1",
            drugName = "Sulfato de zinc",
            presentationLabel = "20 mg/5 mL",
            indication = "Diarrea aguda en pediatría",
            mechanism = "Coadyuvante regenerador epitelial",
            brackets = listOf(
                AgeBracket(1, 5, "1 – 5 años", "20 mg", "5,0 mL", "24 h", "10 – 14 días"),
                AgeBracket(6, 100, "≥ 6 años", "20 mg", "5,0 mL", "24 h", "10 – 14 días")
            )
        ),
        AgeScheme(
            id = "sim-edad-1",
            drugName = "Simeticona suspensión",
            presentationLabel = "40 mg/5 mL",
            indication = "Distensión abdominal y gases",
            mechanism = "Antiflatulento tensioactivo",
            brackets = listOf(
                AgeBracket(1, 5, "1 – 5 años", "20 – 40 mg", "2,5 – 5,0 mL", "8 h", "Según necesidad"),
                AgeBracket(6, 100, "≥ 6 años", "40 – 80 mg", "5,0 – 10,0 mL", "8 h", "Según necesidad")
            )
        ),
        AgeScheme(
            id = "suc-edad-1",
            drugName = "Sucralfato",
            presentationLabel = "1 g/5 mL",
            indication = "Úlcera péptica y esofagitis",
            mechanism = "Citoprotector de mucosa",
            brackets = listOf(
                AgeBracket(1, 6, "1 – 6 años", "500 mg", "2,5 mL", "6 h", "14 días"),
                AgeBracket(7, 100, "≥ 7 años", "1.000 mg", "5,0 mL", "6 h", "14 días")
            )
        )
    )

    val jarabePesoCount: Int get() = weightSchemes.count { it.presentation == PresentationType.JARABE }
    val jarabeEdadCount: Int get() = ageSchemes.size
    val gotasCount: Int get() = weightSchemes.count { it.presentation == PresentationType.GOTAS }
    val ampollaCount: Int get() = weightSchemes.count { it.presentation == PresentationType.AMPOLLA }
    val totalCount: Int get() = weightSchemes.size + ageSchemes.size

    fun initialHistory(now: Long = System.currentTimeMillis()): List<HistoryRecord> = listOf(
        HistoryRecord(
            id = "hist-seed-1",
            timestamp = now - 1000L * 60 * 35,
            mode = CalculationMode.WEIGHT,
            drugName = "Dexametasona",
            presentation = "Jarabe",
            patientLabel = "30 kg",
            resultValue = "22,50 mL",
            formula = "(30,0 kg × 0.3 mg/kg ÷ 2 mg) × 5 mL = 22,50 mL",
            hasAlert = true,
            weightKg = 30.0,
            schemeId = "dex-jar-1"
        ),
        HistoryRecord(
            id = "hist-seed-2",
            timestamp = now - 1000L * 60 * 110,
            mode = CalculationMode.WEIGHT,
            drugName = "Ceftriaxona",
            presentation = "Ampolla",
            patientLabel = "20 kg",
            resultValue = "4,00 mL",
            formula = "400 mg ÷ 100 mg/mL = 4 mL",
            hasAlert = false,
            weightKg = 20.0,
            schemeId = "cef-amp-1"
        ),
        HistoryRecord(
            id = "hist-seed-3",
            timestamp = now - 1000L * 60 * 60 * 22,
            mode = CalculationMode.AGE,
            drugName = "Dextrometorfano",
            presentation = "Jarabe",
            patientLabel = "5 años",
            resultValue = "0,83 – 2,5 mL",
            formula = "4 – 6 años · 15 mg/5 mL · c/4 – 8 h",
            hasAlert = false,
            ageYears = 5,
            schemeId = "dextro-edad-1"
        )
    )

    private fun normalizeGroupKey(name: String): String = name
        .replace(Regex("\\s*\\(200 mg/5 mL\\)", RegexOption.IGNORE_CASE), "")
        .replace(Regex("\\s*\\(Meningitis\\)", RegexOption.IGNORE_CASE), "")
        .replace(Regex("\\s*\\(edad\\)", RegexOption.IGNORE_CASE), "")
        .trim()

    fun getGroupedDrugs(): List<GroupedDrugItem> {
        val wMap = mutableMapOf<String, MutableList<WeightScheme>>()
        val aMap = mutableMapOf<String, MutableList<AgeScheme>>()

        for (s in weightSchemes) {
            val key = normalizeGroupKey(s.drugName)
            wMap.getOrPut(key) { mutableListOf() }.add(s)
        }
        for (s in ageSchemes) {
            val key = normalizeGroupKey(s.drugName)
            aMap.getOrPut(key) { mutableListOf() }.add(s)
        }

        val allKeys = (wMap.keys + aMap.keys).distinct()
        return allKeys.map { key ->
            val wList = wMap[key].orEmpty()
            val aList = aMap[key].orEmpty()
            val cats = mutableListOf<String>()
            if (aList.isNotEmpty()) cats.add("Por edad")
            if (wList.any { it.presentation == PresentationType.JARABE }) cats.add("Jarabe")
            if (wList.any { it.presentation == PresentationType.GOTAS }) cats.add("Gotas")
            if (wList.any { it.presentation == PresentationType.AMPOLLA }) cats.add("Ampolla")

            val total = wList.size + aList.size
            val word = if (total == 1) "esquema" else "esquemas"
            GroupedDrugItem(
                key = key,
                displayName = key,
                weightSchemes = wList,
                ageSchemes = aList,
                categories = cats,
                totalSchemes = total,
                subtitle = "${cats.joinToString(" · ")} · $total $word"
            )
        }.sortedBy { it.displayName.lowercase() }
    }
}
