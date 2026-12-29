package com.smit.frenzyaptitude;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class FormulaDescriptionActivity extends AppCompatActivity {

    private TextView tvTopicTitle, tvFormulaDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_formula_description);

        View mainContainer = findViewById(R.id.mainFormulaDescContainer);
        InsetUtils.applySystemBarInsets(mainContainer, null);

        tvTopicTitle = findViewById(R.id.tvTopicTitle);
        tvFormulaDetails = findViewById(R.id.tvFormulaDetails);

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        String selectedTopic = getIntent().getStringExtra("TOPIC_NAME");

        if (selectedTopic != null) {
            tvTopicTitle.setText(selectedTopic);
            displayFormulaForTopic(selectedTopic);
        }
    }

    private void displayFormulaForTopic(String topic) {
        StringBuilder formulaText = new StringBuilder();

        switch (topic) {
            case "Chain Rule":
                formulaText.append("• Main Formula:\n(M1 * D1 * H1) / W1 = (M2 * D2 * H2) / W2\n\n");
                formulaText.append("• Key Rules:\n");
                formulaText.append("1. More Men -> More Work (Direct)\n");
                formulaText.append("2. More Men -> Less Days (Indirect)\n");
                formulaText.append("3. Working Hours & Days are indirectly proportional.");
                break;

            case "Time and Work":
                formulaText.append("• Basic Work Equation:\nWork Done = Time * Rate\n\n");
                formulaText.append("• Key Formulas:\n");
                formulaText.append("1. If A completes work in 'x' days, 1 day work = 1/x.\n");
                formulaText.append("2. If A is 'k' times as good as B, Ratio of work = k : 1.\n");
                formulaText.append("3. Combined rate (A + B) = 1/x + 1/y = (x + y) / (xy).");
                break;

            case "Problems on Trains":
                formulaText.append("• Speed Formula:\nSpeed = Distance / Time\n\n");
                formulaText.append("• Conversion:\n");
                formulaText.append("1. km/hr to m/s -> Multiply by 5/18\n");
                formulaText.append("2. m/s to km/hr -> Multiply by 18/5\n\n");
                formulaText.append("• Relative Speed:\n");
                formulaText.append("Same direction = S1 - S2\nOpposite direction = S1 + S2");
                break;

            case "Boats and Streams":
                formulaText.append("• Speed Definitions:\n");
                formulaText.append("u = Boat speed in still water\nv = Stream speed\n\n");
                formulaText.append("• Downstream Speed (D) = u + v\n");
                formulaText.append("• Upstream Speed (U) = u - v\n\n");
                formulaText.append("• Formulas:\n");
                formulaText.append("Speed in Still Water (u) = 1/2 * (D + U)\n");
                formulaText.append("Speed of Stream (v) = 1/2 * (D - U)");
                break;

            case "Pipes and Cisterns":
                formulaText.append("• Basic Concept:\n");
                formulaText.append("If pipe fills tank in 'x' hours, part filled in 1 hour = 1/x.\n\n");
                formulaText.append("• Inlet & Outlet:\n");
                formulaText.append("Inlet fills in 'A' hrs, Outlet empties in 'B' hrs.\n");
                formulaText.append("Net part filled in 1 hour = (1/A) - (1/B).\n\n");
                formulaText.append("Positive result = Tank is filling.\nNegative result = Tank is emptying.");
                break;

            case "Percentages":
                formulaText.append("• Percentage Formula:\nPercentage = (Value / Total) * 100\n\n");
                formulaText.append("• Price Increase/Decrease:\n");
                formulaText.append("If price increases by R%, consumption reduction = [R / (100 + R)] * 100%\n\n");
                formulaText.append("• Percentage Comparison:\n");
                formulaText.append("If A is R% more than B, B is [R / (100 + R)] * 100% less than A.");
                break;

            case "Profit and Loss":
                formulaText.append("• Basic Definitions:\n");
                formulaText.append("Gain = SP - CP\nLoss = CP - SP\n\n");
                formulaText.append("• Percentage Formulas:\n");
                formulaText.append("Gain % = (Gain / CP) * 100\nLoss % = (Loss / CP) * 100\n\n");
                formulaText.append("• Selling Price (SP):\n");
                formulaText.append("SP = [(100 + Gain%) / 100] * CP\nSP = [(100 - Loss%) / 100] * CP");
                break;

            case "Ratio and Proportion":
                formulaText.append("• Ratio Concept:\n");
                formulaText.append("A : B = A / B\n\n");
                formulaText.append("• Proportion Concept:\n");
                formulaText.append("If A : B = C : D, then A * D = B * C (Product of Extremes = Product of Means)\n\n");
                formulaText.append("• Mean Proportion:\n");
                formulaText.append("Mean proportional between a and b = sqrt(a * b)");
                break;

            case "Simple and Compound Interest":
                formulaText.append("• Simple Interest (SI):\n");
                formulaText.append("SI = (P * R * T) / 100\nAmount = P + SI\n\n");
                formulaText.append("• Compound Interest (CI):\n");
                formulaText.append("Amount (A) = P * (1 + R/100)^T\nCI = A - P\n\n");
                formulaText.append("• Difference (2 Years):\n");
                formulaText.append("Difference between CI & SI for 2 yrs = P * (R/100)^2");
                break;

            case "Averages":
                formulaText.append("• Average Formula:\n");
                formulaText.append("Average = (Sum of all observations) / (Total number of observations)\n\n");
                formulaText.append("• Key Rules:\n");
                formulaText.append("1. Average of first 'n' natural numbers = (n + 1) / 2\n");
                formulaText.append("2. Average of first 'n' even numbers = n + 1\n");
                formulaText.append("3. Average of first 'n' odd numbers = n");
                break;

            case "Permutations and Combinations":
                formulaText.append("• Permutation (Arrangement):\n");
                formulaText.append("nPr = n! / (n - r)!\n\n");
                formulaText.append("• Combination (Selection):\n");
                formulaText.append("nCr = n! / [r! * (n - r)!]\n\n");
                formulaText.append("• Relation:\n");
                formulaText.append("nPr = nCr * r!");
                break;

            case "Probability":
                formulaText.append("• Probability Formula:\n");
                formulaText.append("P(E) = (Number of Favorable Outcomes) / (Total Number of Outcomes)\n\n");
                formulaText.append("• Key Rules:\n");
                formulaText.append("1. 0 <= P(E) <= 1\n");
                formulaText.append("2. P(E) + P(Not E) = 1");
                break;

            case "Number System":
                formulaText.append("• Dividend Rule:\n");
                formulaText.append("Dividend = (Divisor * Quotient) + Remainder\n\n");
                formulaText.append("• Prime Numbers:\n");
                formulaText.append("Numbers divisible only by 1 and itself (2, 3, 5, 7, 11, 13, 17, ...)\n\n");
                formulaText.append("• Sum Formulas:\n");
                formulaText.append("1. Sum of first n natural numbers = [n(n+1)] / 2\n");
                formulaText.append("2. Sum of squares = [n(n+1)(2n+1)] / 6");
                break;

            case "Logical Reasoning":
                formulaText.append("• Coding & Decoding:\n");
                formulaText.append("Note alphabet positions (A=1, B=2 ... Z=26) and reverse positions (A=26 ... Z=1).\n\n");
                formulaText.append("• Series Completion:\n");
                formulaText.append("Identify arithmetic, geometric, square/cube differences or double series patterns.");
                break;

            case "Blood Relations":
                formulaText.append("• Family Tree Symbols:\n");
                formulaText.append("• (+) Male, (-) Female\n");
                formulaText.append("• (=) Married Couple, (|) Parent-Child\n\n");
                formulaText.append("• Common Terms:\n");
                formulaText.append("1. Father's/Mother's Brother = Uncle\n");
                formulaText.append("2. Father's/Mother's Sister = Aunt\n");
                formulaText.append("3. Brother's/Sister's Son = Nephew\n");
                formulaText.append("4. Brother's/Sister's Daughter = Niece");
                break;

            case "Time, Speed and Distance":
                formulaText.append("• Distance Formula:\nDistance = Speed * Time\n\n");
                formulaText.append("• Average Speed:\nAverage Speed = (Total Distance) / (Total Time)\n\n");
                formulaText.append("• Equal Distance Rule:\nIf a journey is covered at speed 'x' and return at speed 'y':\nAverage Speed = (2xy) / (x + y)");
                break;

            case "Problems on Ages":
                formulaText.append("• Present Age Concept:\nIf present age = x, then age 'n' years ago = (x - n) and age 'n' years hence = (x + n).\n\n");
                formulaText.append("• Ratio Method:\nIf present age ratio = a : b, let ages be ax and bx.");
                break;

            case "Partnership":
                formulaText.append("• Profit Share Formula:\n(Profit of A) : (Profit of B) = (Investment of A * Time A) : (Investment of B * Time B)\n\n");
                formulaText.append("• Working Partner:\nA working partner gets salary/commission before profit distribution.");
                break;

            case "Mensuration & Area":
                formulaText.append("• Square:\nArea = a^2, Perimeter = 4a\n\n");
                formulaText.append("• Rectangle:\nArea = l * b, Perimeter = 2(l + b)\n\n");
                formulaText.append("• Circle:\nArea = pi * r^2, Circumference = 2 * pi * r");
                break;

            case "Coding and Decoding":
                formulaText.append("• Letter Shift:\nLook for +1, +2, -1, -2 or reverse letter substitution.\n\n");
                formulaText.append("• Opposite Pairs:\nA-Z, B-Y, C-X, D-W, E-V, F-U, G-T, H-S, I-R, J-Q, K-P, L-O, M-N.");
                break;

            default:
                formulaText.append("Formula details for ").append(topic).append(" will be updated soon.");
                break;
        }

        tvFormulaDetails.setText(formulaText.toString());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
