package uk.gov.hmcts.reform.orgrolemapping.domain.model.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class JudicialOfficeHolder {

    @UtilityClass
    public static final class Office {

        @UtilityClass
        public static final class Employment {

            // specific office values
            public static final String PRESIDENT_OF_TRIBUNAL_SALARIED
                = "EMPLOYMENT President of Tribunal-Salaried";
            public static final String PRESIDENT_ET_SCOTLAND_SALARIED
                = "EMPLOYMENT President Employment Tribunals (Scotland)-Salaried";
            public static final String VICE_PRESIDENT_SALARIED
                = "EMPLOYMENT Vice President-Salaried";
            public static final String REGIONAL_EMPLOYMENT_JUDGE_SALARIED
                = "EMPLOYMENT Regional Employment Judge-Salaried";

            // generic values
            public static final String EMPLOYMENT_JUDGE_SALARIED
                = "EMPLOYMENT Employment Judge-Salaried";
            public static final String EMPLOYMENT_JUDGE_FEE_PAID
                = "EMPLOYMENT Employment Judge-Fee-Paid";

            // tribunal member (group)
            public static final String TRIBUNAL_MEMBER_FEE_PAID
                = "EMPLOYMENT Tribunal Member-Fee-Paid";

            // additional roles
            public static final String ACTING_REGIONAL_EMPLOYMENT_JUDGE_SALARIED
                = "EMPLOYMENT Acting Regional Employment Judge-Salaried";

        }

        @UtilityClass
        public static final class IAC {
            // tribunal member (group)
            public static final String RESIDENT_OF_TRIBUNAL_JUDGE
                    = "IAC Resident Tribunal Judge";
            public static final String ACTING_RESIDENT_JUDGE
                    = "IAC Acting Resident Judge";

        }

        @UtilityClass
        public static final class Possessions {
            // tribunal member (group)
            public static final String POSSESSION_JUDGE_FEE_PAID
                    = "Possession Fee paid";
            public static final String POSSESSION_JUDGE_SALARIED
                    = "Possession Salaried";
            public static final String POSSESSION_CIRCUIT_JUDGE_SALARIED
                    = "Possession Circuit Judge Salaried";
            public static final String POSSESSION_CIRCUIT_JUDGE_FEE_PAID
                    = "Possession Circuit Judge Fee paid";
            public static final String POSSESSION_LEADERSHIP_JUDGE_SALARIED
                    = "Possession Leadership Judge Salaried";

        }

        @UtilityClass
        public static final class FR {
            // tribunal member (group)
            public static final String FR_JUDGE_FEE_PAID
                    = "FINANCIAL REMEDY - Fee paid";
            public static final String FR_JUDGE_SALARIED
                    = "FINANCIAL REMEDY - Salaried";
            public static final String FR_LEADERSHIP_JUDGE_SALARIED
                    = "FINANCIAL REMEDY - Leadership Judge - Salaried";

        }

        @UtilityClass
        public static final class PrivateLaw {
            // tribunal member (group)
            public static final String TRIBUNAL_JUDGE_FEE_PAID
                = "PRIVATELAW Tribunal Judge – Fee Paid";
            //TODO NBP PRL or PRIVATELAW
            public static final String DISTRICT_JUDGE_SALARIED
                = "PRL District Judge - Salaried";
            public static final String CIRCUIT_JUDGE_SALARIED
                = "PRL Circuit Judge - Salaried";
            public static final String DISTRICT_JUDGE_FEE_PAID
                = "PRL District Judge - Fee paid";
            public static final String CIRCUIT_JUDGE_FEE_PAID
                = "PRL Circuit Judge - Fee Paid";
            public static final String SENIOR_JUDGE_SALARIED
                = "PRL SENIOR Judge - Salaried";
            public static final String FL401_JUDGE_FEE_PAID
                = "PRL FL401 Judge - Fee Paid";
            public static final String FL401_JUDGE_SALARIED
                = "PRL FL401 Judge - Salaried";
            public static final String MAGISTRATE_VOLUNTARY
                = "PRL Magistrate-Voluntary ";
        }
    }

}
