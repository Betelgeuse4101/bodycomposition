package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ExpandableListView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstructionsActivity extends AppCompatActivity {

    private ExpandableListView expandableListView;
    private MaterialButton btnStartMeasurements;
    private List<String> listGroupTitles;
    private Map<String, List<String>> listChildDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructions);

        initViews();
        setupToolbar();
        prepareData();
        setupExpandableList();
        setupButton();
        setupBackPressedCallback();
    }

    private void initViews() {
        expandableListView = findViewById(R.id.expandableListView);
        btnStartMeasurements = findViewById(R.id.btnStartMeasurements);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.measurement_guide_title);
        }
        toolbar.setNavigationContentDescription(R.string.measurement_guide_back);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void prepareData() {
        listGroupTitles = new ArrayList<>();
        listChildDetails = new HashMap<>();

        // Общие требования к измерениям
        listGroupTitles.add(getString(R.string.measurement_group_preparation));
        List<String> generalRequirements = new ArrayList<>();
        generalRequirements.add("Измерения должны проводиться специальным выверенным инструментарием: антропометром, толстотным циркулем, сантиметровой лентой, калипером, медицинскими весами.");
        generalRequirements.add("Испытуемый должен быть обнажен до плавок, босиком. Температура в помещении должна быть не ниже 18 градусов Цельсия.");
        generalRequirements.add("Измерения лучше проводить в утренние часы, натощак.");
        generalRequirements.add("Правильная антропометрическая стойка: пятки вместе, носки врозь, ноги выпрямлены, живот подобран, руки опущены вдоль туловища.");
        generalRequirements.add("Голова должна быть зафиксирована так, чтобы верхний край козелка ушной раковины и нижний край глазницы находились в одной горизонтальной плоскости.");
        generalRequirements.add("Точность измерений: допустимые отклонения при двукратном измерении не должны превышать 2-3 миллиметров.");
        listChildDetails.put(listGroupTitles.get(0), generalRequirements);

        // Измерение жировых складок
        listGroupTitles.add(getString(R.string.measurement_group_skinfolds));
        List<String> skinfolds = new ArrayList<>();
        skinfolds.add("ОБЩАЯ ТЕХНИКА ИЗМЕРЕНИЯ:\n\nДвумя пальцами левой руки захватите участок кожи и оттяните складку высотой не более 1 сантиметра. Складка должна захватываться строго вертикально. Наложите калипер на образовавшуюся складку и зафиксируйте толщину складки в миллиметрах. Каждое измерение рекомендуется проводить 2-3 раза и брать среднее значение.");
        skinfolds.add("1. ЖИРОВАЯ СКЛАДКА НА ГРУДИ:\n\nИзмеряется у мужчин на уровне соска между передней и подмышечной линиями. У женщин измеряется на середине расстояния между подмышечной впадиной и соском.");
        skinfolds.add("2. ЖИРОВАЯ СКЛАДКА НА ЖИВОТЕ:\n\nИзмеряется справа от пупка, отступив примерно 5 сантиметров от пупочного кольца.");
        skinfolds.add("3. ЖИРОВАЯ СКЛАДКА НА БЕДРЕ:\n\nИзмеряется на передней поверхности бедра, в верхней трети, над прямой мышцей бедра.");
        skinfolds.add("4. ЖИРОВАЯ СКЛАДКА НА ТРИЦЕПСЕ:\n\nИзмеряется на задней поверхности плеча, на середине расстояния между акромиальным отростком лопатки и локтевым отростком. Рука должна быть расслаблена и свободно свисать вдоль туловища.");
        skinfolds.add("5. ПОДЛОПАТОЧНАЯ ЖИРОВАЯ СКЛАДКА:\n\nИзмеряется под нижним углом лопатки, складка берется под углом примерно 45 градусов к позвоночнику.");
        skinfolds.add("6. НАДПОДВЗДОШНАЯ ЖИРОВАЯ СКЛАДКА:\n\nИзмеряется над гребнем подвздошной кости, примерно на середине расстояния между передней и задней подвздошными остями.");
        skinfolds.add("7. ПОДМЫШЕЧНАЯ ЖИРОВАЯ СКЛАДКА:\n\nИзмеряется на уровне соска по средней подмышечной линии.");
        skinfolds.add("8. ЖИРОВАЯ СКЛАДКА НА ГОЛЕНИ:\n\nИзмеряется на задней поверхности голени, в месте наибольшего развития икроножной мышцы. Данная складка измеряется только у мужчин.");
        listChildDetails.put(listGroupTitles.get(1), skinfolds);

        // Измерение окружностей
        listGroupTitles.add(getString(R.string.measurement_group_circumferences));
        List<String> circumferences = new ArrayList<>();
        circumferences.add("ОБЩАЯ ТЕХНИКА ИЗМЕРЕНИЯ:\n\nСантиметровая лента должна прилегать плотно к измеряемой части тела, но без вдавливания в кожу. Лента располагается строго горизонтально. Измерения проводятся при расслабленных мышцах, если не указано иное.");
        circumferences.add("1. ОКРУЖНОСТЬ ПЛЕЧА:\n\nИзмеряется в месте наибольшего развития мышц плеча. Рука должна быть расслаблена и свободно опущена вдоль туловища.");
        circumferences.add("2. ОКРУЖНОСТЬ ПРЕДПЛЕЧЬЯ:\n\nИзмеряется в месте наибольшего развития мышц предплечья. Рука расслаблена, ладонь повернута вверх.");
        circumferences.add("3. ОКРУЖНОСТЬ БЕДРА:\n\nИзмеряется в наиболее развитой верхней части бедра. Лента сзади проходит под ягодичной складкой. Испытуемый стоит прямо, ноги вместе, мышцы расслаблены.");
        circumferences.add("4. ОКРУЖНОСТЬ ГОЛЕНИ:\n\nИзмеряется в месте наибольшего развития икроножной мышцы. Нога расслаблена, вес тела равномерно распределен на обе ноги.");
        listChildDetails.put(listGroupTitles.get(2), circumferences);

        // Измерение диаметров
        listGroupTitles.add(getString(R.string.measurement_group_diameters));
        List<String> diameters = new ArrayList<>();
        diameters.add("ОБЩАЯ ТЕХНИКА ИЗМЕРЕНИЯ:\n\nВозьмите ножки циркуля между указательным и большим пальцами. Кончиками средних пальцев найдите соответствующие анатомические ориентиры и под контролем пальцев плотно прижмите к ним концевые утолщения циркуля. Снимите показания по шкале с точностью до 0,5 сантиметра.");
        diameters.add("1. ДИАМЕТР ДИСТАЛЬНОГО ЭПИФИЗА ПЛЕЧА:\n\nИзмерьте расстояние между наружным и внутренним надмыщелками плечевой кости в области локтевого сустава. Это наиболее выступающие костные точки по бокам локтя.");
        diameters.add("2. ДИАМЕТР ДИСТАЛЬНЫХ ЭПИФИЗОВ ПРЕДПЛЕЧЬЯ:\n\nИзмерьте расстояние между шиловидными отростками лучевой и локтевой костей. Эти точки легко прощупываются по бокам запястья со стороны мизинца и большого пальца.");
        diameters.add("3. ДИАМЕТР ДИСТАЛЬНОГО ЭПИФИЗА БЕДРА:\n\nИзмерьте расстояние между внутренним и наружным надмыщелками бедренной кости в области коленного сустава. Это наиболее выступающие костные точки по бокам колена.");
        diameters.add("4. ДИАМЕТР ДИСТАЛЬНОГО ЭПИФИЗА ГОЛЕНИ:\n\nИзмерьте расстояние между внутренней и наружной лодыжками голени в области голеностопного сустава. Это костные выступы по бокам щиколотки.");
        listChildDetails.put(listGroupTitles.get(3), diameters);

        // Основные антропометрические данные
        listGroupTitles.add(getString(R.string.measurement_group_height_weight_age));
        List<String> basicData = new ArrayList<>();
        basicData.add("ИЗМЕРЕНИЕ РОСТА:\n\nРост измеряется с помощью ростомера или антропометра. Испытуемый стоит в правильной антропометрической стойке босиком на жесткой площадке. Планка ростомера опускается до соприкосновения с верхушечной точкой головы. Результат фиксируется в сантиметрах.");
        basicData.add("ИЗМЕРЕНИЕ ВЕСА:\n\nВзвешивание проводится на медицинских весах. Перед взвешиванием весы необходимо откалибровать (установить на ноль). Испытуемый стоит неподвижно в центре платформы. Результат фиксируется в килограммах с точностью до 0,1 кг.");
        basicData.add("ИЗМЕРЕНИЕ ВОЗРАСТА:\n\nФиксируется полное количество лет испытуемого на момент проведения измерений.");
        listChildDetails.put(listGroupTitles.get(4), basicData);

        // Полезные советы
        listGroupTitles.add(getString(R.string.measurement_group_tips));
        List<String> tips = new ArrayList<>();
        tips.add("Для получения наиболее точных результатов рекомендуется проводить каждое измерение 2-3 раза и брать среднее арифметическое значение.");
        tips.add("Все измерения на правой и левой сторонах тела могут отличаться. В протокол рекомендуется записывать измерения правой стороны, если нет специальных указаний.");
        tips.add("Измерения не должны длиться более 10-15 минут, чтобы избежать утомления испытуемого и искажения результатов.");
        tips.add("При измерении жировых складок важно захватывать именно кожно-жировую складку, не захватывая мышечную ткань.");
        tips.add("Для измерения окружностей используйте сантиметровую ленту, которая не растягивается. Прорезиненную ленту рекомендуется менять после 50 измерений.");
        listChildDetails.put(listGroupTitles.get(5), tips);
    }

    private void setupExpandableList() {
        expandableListView.setAdapter(new InstructionsAdapter(this, listGroupTitles, listChildDetails));
    }

    private void setupButton() {
        btnStartMeasurements.setOnClickListener(v -> {
            Intent intent = new Intent(InstructionsActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
