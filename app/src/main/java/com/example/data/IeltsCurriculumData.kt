package com.example.data

import com.example.model.DimensionInfo
import com.example.model.ForecastGroup
import com.example.model.ForecastQuestion
import com.example.model.LinkingGroup
import com.example.model.MatchLevel
import com.example.model.MatchedQuestionHint
import com.example.model.StudyDayPlan
import com.example.model.TemplateSection
import com.example.model.TemplateSegment
import com.example.model.ThinkingFramework
import com.example.model.VocabPair

object IeltsCurriculumData {

    private val rawGroups = listOf(
        "G1|Xã hội & Hạnh phúc|Giới trẻ kém hạnh phúc & áp lực thành công|g|Ngày 1|Q5 Young people richer, healthier but less happy: causes + solutions;Q20 Parents pressure children: reason + positive/negative|Hectic lifestyle + materialism -> stress, burnout, social comparison -> lower life satisfaction -> work-life balance, mental health support, offline community|chronic stress=căng thẳng mãn tính;fall into the social comparison trap=sa vào bẫy so sánh xã hội;a sense of inadequacy=cảm giác không đủ tốt;erode life satisfaction=bào mòn sự hài lòng với cuộc sống;strike a healthy work-life balance=cân bằng công việc – cuộc sống|Young adults who scroll through curated images of luxury lifestyles often equate success with possessions, which fuels anxiety and a sense of inadequacy despite their material comfort.",
        "G2|Xã hội & Hạnh phúc|Người nổi tiếng, vật chất & hình mẫu|g|Ngày 2|Q26 Celebrities famous for glamour/wealth = bad example for teens|Media romanticizes extravagant lifestyles -> success = possessions -> unrealistic aspirations, financial pressure -> promote self-made role models|romanticize extravagant lifestyles=lãng mạn hóa lối sống xa hoa;equate success with material possessions=đánh đồng thành công với của cải;cultivate unrealistic expectations=nuôi dưỡng kỳ vọng phi thực tế;self-made role models=hình mẫu tự thân lập nghiệp;seek instant gratification=tìm kiếm sự thỏa mãn tức thời|Influencers flaunting designer goods lead teenagers to pursue status through spending, resulting in debt, lower self-esteem and a distorted sense of what makes a fulfilling life.",
        "G3|Xã hội & Hạnh phúc|Vai trò gia đình, giới & nghề nghiệp|y|Ngày 3|Q6 Fathers stay home, mothers work: reasons + evaluation;Q14 Women equal role in police/military|Long working hours, economic pressure -> role reversal, less time for family -> gender equality, closer bonds -> recruit by individual capability, not gender|shoulder familial responsibilities=gánh vác trách nhiệm gia đình;challenge traditional gender stereotypes=thách thức định kiến giới;foster emotional bonds=vun đắp gắn kết tình cảm;merit-based recruitment=tuyển dụng dựa trên năng lực;dual-income households=gia đình hai nguồn thu nhập|With soaring living costs and demanding careers, many couples share breadwinning and childcare, which weakens outdated stereotypes and lets each parent contribute according to ability rather than gender.",
        "G4|Sức khỏe & Thể thao|Lối sống ít vận động & công nghệ|y|Ngày 4|Q10 Older people do not exercise enough: reasons + solutions;Q9 Handheld video games harmful to individual/society|Tight schedules + screens -> sedentary lifestyle -> obesity, cardiovascular disease, anxiety, isolation -> community programmes, awareness, screen-time limits|lead a sedentary lifestyle=sống lối sống ít vận động;be prone to obesity=dễ béo phì;cardiovascular disease=bệnh tim mạch;curb screen time=hạn chế thời gian dùng màn hình;community-based exercise programmes=chương trình tập luyện cộng đồng|Spending hours on handheld devices replaces physical activity, so sedentary habits gradually raise the risk of obesity and cardiovascular disease while weakening real-life social ties.",
        "G5|Sức khỏe & Thể thao|Thể thao: đầu tư, chuyên nghiệp & tự do|n|Ngày 5|Q12 Serious sports vs leisure sports for children;Q13 Ban dangerous sports vs freedom;Q15 Funding for top athletes vs ordinary people;Q21 Olympic preparation vs children sports|Elite funding -> national pride, role models; public facilities -> healthier citizens -> lower healthcare burden; dangerous sports -> informed consent + safety regulation|instil national pride=khơi dậy niềm tự hào dân tộc;ease the burden on healthcare systems=giảm gánh nặng cho hệ thống y tế;grassroots sports=thể thao phong trào;informed risk-taking=chấp nhận rủi ro có hiểu biết;foster resilience and teamwork=rèn sự kiên cường và tinh thần đồng đội|Funding elite athletes inspires national pride, whereas accessible public facilities keep ordinary citizens healthy, so a balanced budget serves both prestige and public well-being.",
        "G6|Giáo dục|Mô hình học tập & giá trị môn học|n|Ngày 6|Q7 Homeschooling: advantages outweigh disadvantages;Q11 Online courses replace face-to-face teaching;Q19 Art classes compulsory in high school;Q22 Arts valued as much as technology|Flexibility, tailored pace -> but less peer interaction, weaker soft skills; arts -> creativity, emotional expression, cultural identity|remove geographical barriers=xóa bỏ rào cản địa lý;a tailored learning experience=trải nghiệm học tập cá nhân hóa;stimulate divergent thinking=kích thích tư duy đa chiều;hone soft skills=trau dồi kỹ năng mềm;holistic development=phát triển toàn diện|Online platforms remove geographical barriers for rural learners, yet reduced face-to-face interaction can hinder the soft skills that employers value.",
        "G7|Giáo dục|Chi tiêu công cho giáo dục & trách nhiệm|n|Ngày 7|Q1 Government pays university fees: advantages outweigh disadvantages;Q27 Government vs parents transport children to school|Public funding -> equal access -> skilled workforce -> but heavy tax burden, graduate surplus -> targeted subsidies|promote equality of opportunity=thúc đẩy cơ hội bình đẳng;subsidise tuition fees=trợ cấp học phí;a skilled and productive workforce=lực lượng lao động giỏi và năng suất;place a strain on public finances=gây áp lực lên ngân sách công;mitigate educational inequality=giảm bất bình đẳng giáo dục|Subsidised tuition allows talented students from low-income families to enter university, which expands the skilled workforce even though it places a strain on public finances.",
        "G8|Môi trường & Giao thông|Giao thông xanh & chính sách|y|Ngày 8|Q4 Roads vs public transport spending;Q28 Cars replace bikes vs bikes replace cars;Q23 Higher fuel prices solve environmental problems|Car dependence -> congestion, emissions, inactivity -> invest in public transport, cycle lanes, fuel taxes -> cleaner air, healthier citizens|alleviate traffic congestion=giảm ùn tắc giao thông;cut carbon emissions=cắt giảm khí thải carbon;cycling infrastructure=hạ tầng xe đạp;sustainable mobility=di chuyển bền vững;incentivise greener alternatives=khuyến khích lựa chọn xanh hơn|Investing in reliable public transport and cycle lanes persuades commuters to leave their cars at home, easing congestion, cutting emissions and encouraging physical activity at once.",
        "G9|Môi trường & Giao thông|Bảo tồn, hợp tác quốc tế & di sản|n|Ngày 9|Q2 International cooperation: environment vs business;Q24 Animal extinction is natural;Q25 Which old buildings to preserve|Cross-border problems -> need cooperation; human-driven extinction -> ecosystem imbalance -> protect; heritage value vs high maintenance cost|tackle transnational issues=giải quyết vấn đề xuyên quốc gia;disrupt the ecological balance=phá vỡ cân bằng sinh thái;habitat destruction=phá hủy môi trường sống;preserve cultural heritage=bảo tồn di sản văn hóa;divert resources from pressing needs=chuyển nguồn lực khỏi nhu cầu cấp thiết|Because pollution and illegal logging cross national borders, only coordinated international action can protect habitats and the ecological balance they sustain.",
        "G10|Tội phạm & Xã hội|Tội phạm, tái phạm & công bằng|n|Ngày 10|Q8 Young offenders punished like adults;Q18 Prisoners reoffend after release: why + solutions;Q3 Perfect society: key element + how to achieve|Weak deterrence, no skills -> reoffending, cycle of crime -> rehabilitation, vocational training; justice + equality = foundation of ideal society|act as a deterrent=đóng vai trò răn đe;reduce recidivism=giảm tỷ lệ tái phạm;vocational training=đào tạo nghề;reintegrate into society=tái hòa nhập xã hội;an impartial legal system=hệ thống pháp luật công bằng|Without vocational skills and social support, ex-prisoners struggle to find legitimate work, so rehabilitation programmes are vital to reduce recidivism.",
        "G11|Công nghệ & Khoa học|Chi tiêu khoa học & quyền riêng tư số|y|Ngày 11|Q16 Money for researching another planet (Mars);Q29 Space exploration spending not justified;Q17 Putting personal information online|Costly space research -> diverts funds from poverty but yields spin-offs; online convenience -> hacking, identity theft -> privacy erosion|technological spin-offs=thành tựu công nghệ phái sinh;divert funds from pressing issues=chuyển ngân sách khỏi vấn đề cấp bách;identity theft=đánh cắp danh tính;erode privacy=xói mòn quyền riêng tư;yield long-term benefits=mang lại lợi ích dài hạn|Although sharing personal data online offers quick, convenient services, it exposes users to hacking and identity theft, gradually eroding trust in digital systems."
    )

    val forecastGroups: List<ForecastGroup> = rawGroups.map { raw ->
        val f = raw.split("|")
        val qs = f[5].split(";").map { qStr ->
            val parts = qStr.trim().split(" ", limit = 2)
            ForecastQuestion(
                code = parts.firstOrNull().orEmpty(),
                text = parts.getOrElse(1) { qStr }
            )
        }
        val vocab = f[7].split(";").mapNotNull { pair ->
            val kv = pair.split("=")
            if (kv.size >= 2) VocabPair(kv[0].trim(), kv[1].trim()) else null
        }
        ForecastGroup(
            id = f[0],
            topic = f[1],
            name = f[2],
            matchLevel = MatchLevel.fromCode(f[3]),
            day = f[4],
            questions = qs,
            axis = f[6].split("->").map { it.trim() },
            vocab = vocab,
            example = f[8]
        )
    }

    val topics: List<String> = forecastGroups.map { it.topic }.distinct()

    val questionMap: Map<String, String> = buildMap {
        forecastGroups.forEach { group ->
            group.questions.forEach { q ->
                val num = q.code.removePrefix("Q")
                put(num, q.text)
            }
        }
    }

    val allQuestions: List<Pair<String, String>> = forecastGroups.flatMap { group ->
        group.questions.map { q -> q.code to q.text }
    }.sortedBy { (code, _) -> code.removePrefix("Q").toIntOrNull() ?: 999 }

    private val enChains = mapOf(
        "P1" to "Public: social equity, equal access -> overcrowded, long waiting times, lower quality -> public dissatisfaction //Private: higher, individualised quality, innovation -> higher costs -> unequal access, neglect of long-term social benefits",
        "P2" to "Widespread foreign media -> promotes global lifestyles -> drift away from local traditions //MNCs standardise products and branding -> products become uniform -> local businesses struggle to compete //Cultural homogenisation -> erodes heritage and sense of belonging -> threatens traditional values",
        "P3" to "Addictive design (algorithms, infinite scrolling, notifications) -> excessive time online -> addiction, harm to mental well-being //Short-form engaging content -> rapid consumption, prolonged screen time -> social isolation //Uplifting news -> fosters optimism and social cohesion //Sensational news -> emotional fatigue, desensitisation to violence, imitation //Misleading news -> distorts events, causes panic, erodes public trust",
        "P4" to "Heavy reliance on fossil fuels -> environmental pollution //Job creation -> rural-to-urban migration -> urbanisation -> strain on infrastructure, unemployment, housing shortages, crime //Urban expansion -> deforestation -> habitat destruction -> biodiversity loss -> species extinction",
        "P5" to "Ageing population -> strain on public services and pensions -> labour shortage -> lower productivity -> hindered growth //Overburdened healthcare and welfare -> higher public spending -> heavier financial burden //Rapid population growth -> traffic jams, air pollution, household waste",
        "P6" to "Higher disposable income -> greater purchasing power -> spend on luxury goods and travel -> stimulate consumer spending and growth //Better welfare -> reduced financial insecurity -> access to education and healthcare -> social stability //Gender equality -> more women join the workforce -> dual-income families //Greater individual freedom -> delay marriage and childbirth -> optimise personal quality of life //Health awareness -> demand for organic food -> promote a green economy",
        "P7" to "Seek convenience and instant gratification -> choose fast food, plastic bags, short videos, food delivery -> sacrifice long-term benefits //Desire for social recognition -> fast fashion, idolisation of celebrities -> excessive spending -> financial pressure //Greed and weak moral compass -> deceive, exploit, commit crime //Need for stability -> avoid job-hopping, prefer secure jobs //Pursuit of happiness and passion -> quit high-paying jobs, value experiences over possessions",
        "P8" to "Children: underdeveloped cognition, lack impulse control, imitate others -> screen addiction, poorer academic performance //Teenagers: identity crisis, FOMO, peer pressure -> social comparison, low self-esteem, depression; chase trends -> financial strain on parents //Older people: physical decline, loss of earning capacity, struggle with technology -> dependence, social isolation",
        "P9" to "Hectic lifestyles, tight schedules -> less family time, stress, burnout -> deteriorating mental health //Media romanticises extravagant lifestyles -> social comparison trap -> pursue material success for status -> debt, anxiety //Consumerism -> mass production -> massive waste, fast fashion",
        "P10" to "Family: parents work long hours -> lack of supervision, bad influences, no emotional support -> stress, behavioural problems //Schools: overemphasise theory, rote memorisation, one-size-fits-all -> lack practical skills -> unemployment, lower productivity //Businesses: maximise profit, aggressive advertising -> overconsumption, obesity, pollution //Government: poor governance, weak enforcement -> inequality, hinders sustainable development"
    )

    private val rawFrameworks = listOf(
        "P1|Công – Tư (Public vs Private)|Khi đề so sánh công vs tư, ai nên chi trả?|Công: công bằng xã hội, tiếp cận bình đẳng -> quá tải, chờ lâu, chất lượng kém -> bất mãn //Tư: dịch vụ tốt, cá nhân hóa, đổi mới -> đắt đỏ -> bất bình đẳng, bỏ qua lợi ích dài hạn|Công = nhà nước sở hữu, thuế tài trợ, phi lợi nhuận;Tư = vì lợi nhuận, cạnh tranh, thị trường;DN nhà nước: vì cộng đồng nhưng thủ tục rườm rà, quyết định chậm;DN tư: đổi mới, phản ứng nhanh nhưng bỏ qua lợi ích lâu dài|Public services promote {{social equity}} as everyone has {{equal access}}, yet {{overcrowded}} facilities cause {{long waiting times}} and {{public dissatisfaction}}, whereas private providers {{drive innovation}} but may {{perpetuate social inequality}}.|public sector=khu vực công;private sector=khu vực tư;state-funded=nhà nước tài trợ|promote social equity=thúc đẩy công bằng xã hội;bureaucratic procedures=thủ tục quan liêu;neglect long-term social benefits=bỏ qua lợi ích dài hạn;perpetuate social inequality=duy trì bất bình đẳng|1:Trợ cấp học phí công: công bằng nhưng tốn thuế;27:Xe buýt công vs phụ huynh tự đưa đón;7:Trường công vs học tại nhà;15:Ngân sách công cho VĐV vs người dân;4:Đầu tư công cho đường vs giao thông công cộng;29:Chi công cho vũ trụ vs nhu cầu cấp thiết",
        "P2|Toàn cầu hóa|Truyền thông và tập đoàn đa quốc gia ảnh hưởng bản sắc ra sao?|Truyền thông ngoại lan rộng -> lối sống toàn cầu -> xa rời truyền thống //MNC tiêu chuẩn hóa -> sản phẩm giống nhau -> DN địa phương khó cạnh tranh //Đồng nhất văn hóa -> xói mòn di sản, gắn kết cộng đồng|Cultural homogenisation = văn hóa bị đồng nhất;Chợ truyền thống, làng nghề mai một;Thành phố ngày càng giống nhau|The {{widespread dissemination}} of foreign media promotes {{global lifestyles}}, so people {{drift away from}} local customs, and {{cultural homogenisation}} may {{erode cultural heritage}} and {{weaken the sense of belonging}}.|tradition=truyền thống;local business=DN địa phương;global culture=văn hóa toàn cầu|cultural homogenisation=đồng nhất văn hóa;erode cultural heritage=xói mòn di sản;diminish cultural distinctiveness=làm mờ bản sắc;undermine cultural diversity=suy giảm đa dạng văn hóa|2:Hợp tác quốc tế: lợi ích kinh tế nhưng rủi ro bản sắc;25:Bảo tồn nhà cổ = giữ bản sắc;22:Nghệ thuật lưu giữ giá trị văn hóa;26:Truyền thông toàn cầu lan lối sống xa hoa",
        "P3|Mạng xã hội & Công nghệ|Vì sao MXH và Internet gây nghiện, ảnh hưởng hành vi?|Thiết kế gây nghiện (thuật toán, cuộn vô hạn, thông báo) -> online quá nhiều -> nghiện, sức khỏe tinh thần suy giảm //Nội dung ngắn, cuốn hút -> tiêu thụ nhanh -> ít tương tác, cô đơn //Tin tích cực -> lạc quan, gắn kết //Tin giật gân -> chai lì với bạo lực, bắt chước //Tin sai lệch -> hoang mang, mất niềm tin|Nền tảng tối đa hóa mức độ tương tác;Người dùng bắt chước nội dung phổ biến nên tác động lan rộng cả xã hội;Hệ quả: ít vận động, cô đơn, sức khỏe thể chất và tinh thần xuống cấp|Platforms are {{intentionally designed to be addictive}} through {{algorithm-driven recommendations}} and {{infinite scrolling}}, which {{prolong screen time}} and {{harm mental well-being}}; {{misleading news}} can {{erode public trust}}.|social media=mạng xã hội;screen time=thời gian màn hình;fake news=tin giả|maximise user engagement=tối đa hóa tương tác;technology addiction=nghiện công nghệ;become desensitised to violence=chai lì bạo lực;shape public opinion=định hướng dư luận|9:Game cầm tay: thiết kế gây nghiện, ít vận động;17:Chia sẻ dữ liệu online: tiện lợi nhưng rủi ro;5:MXH gây so sánh, cô lập, kém hạnh phúc;26:Influencer lan truyền lối sống xa hoa;11:Học online: dễ xao nhãng, thiếu tương tác",
        "P4|Công nghiệp hóa & Đô thị hóa|Công nghiệp hóa kéo theo ô nhiễm, di cư và mất môi trường sống thế nào?|Phụ thuộc nhiên liệu hóa thạch -> ô nhiễm môi trường //Tạo việc làm -> di cư nông thôn–thành thị -> đô thị hóa -> áp lực hạ tầng, thất nghiệp, thiếu nhà, tội phạm //Mở rộng đô thị -> phá rừng -> mất môi trường sống -> suy giảm đa dạng sinh học -> tuyệt chủng|Đô thị hóa = tăng dân số thành thị + chuyển dịch cơ cấu kinh tế;Phản biện đề tăng giá xăng/cấm xe xăng: chuyển xanh đột ngột gây hại kinh tế và đời sống;Một chain dùng chung cho đề tuyệt chủng, bảo vệ động vật, đa dạng sinh học|{{Heavy reliance on fossil fuels}} causes pollution, while {{rural-to-urban migration}} puts {{pressure on infrastructure}}; {{urban expansion}} brings {{deforestation}} and {{habitat destruction}}, driving {{species extinction}}.|pollution=ô nhiễm;deforestation=phá rừng;urban area=khu đô thị|rural-to-urban migration=di cư nông thôn–thành thị;exacerbate housing shortages=làm trầm trọng thiếu nhà;habitat destruction=phá hủy môi trường sống;biodiversity loss=mất đa dạng sinh học|24:Tuyệt chủng: phá rừng -> mất nơi ở -> suy giảm loài;23:Tăng giá xăng: phản biện bằng thiệt hại kinh tế;28:Xe cá nhân gây ô nhiễm, tắc đường;4:Giao thông công cộng giảm áp lực đô thị;2:Môi trường xuyên biên giới cần hợp tác;25:Bảo tồn vs mở rộng đô thị",
        "P5|Dân số tăng nhanh / già hóa|Dân số già hoặc tăng nhanh gây áp lực gì cho chính phủ?|Già hóa -> áp lực dịch vụ công, quỹ hưu trí -> thiếu lao động trẻ -> năng suất giảm -> cản trở tăng trưởng //Quá tải y tế, phúc lợi -> chi tiêu công tăng -> gánh nặng tài chính //Dân số tăng nhanh -> tắc đường, ô nhiễm không khí, rác thải sinh hoạt|Ageing population = dân số già hóa;Cả tăng nhanh lẫn già hóa đều tạo áp lực lên chính phủ;Dùng cho đề về người già, giao thông, môi trường đô thị|An {{ageing population}} puts a {{strain on pension systems}} and {{overburdens healthcare}}, while a {{shrinking workforce}} can {{hinder sustainable growth}}; rapid growth causes {{traffic congestion}}.|elderly=người cao tuổi;workforce=lực lượng lao động;population growth=tăng dân số|place a strain on pension systems=gây áp lực quỹ hưu trí;overburden public healthcare=quá tải y tế công;labour shortage=thiếu hụt lao động;hinder sustainable growth=cản trở tăng trưởng bền vững|10:Người già ít vận động: y tế quá tải;4:Dân số tăng, tắc đường, ưu tiên giao thông công cộng;28:Đô thị đông đúc: xe đạp vs ô tô;1:Chi phí giáo dục công khi dân số thay đổi;16:Dân số tăng, tìm hành tinh khác (Mars)",
        "P6|Cuộc sống tốt lên|Lương, phúc lợi, tiến bộ xã hội thay đổi lựa chọn sống ra sao?|Lương cải thiện -> sức mua tăng -> chi hàng xa xỉ, du lịch -> kích thích tiêu dùng, tăng trưởng //Phúc lợi tăng -> ít lo rủi ro tài chính -> tiếp cận giáo dục, y tế -> ổn định xã hội //Bình đẳng giới -> phụ nữ đi làm -> gia đình 2 nguồn thu nhập //Tự do cá nhân -> trì hoãn kết hôn, sinh con -> tối ưu chất lượng sống //Ý thức sức khỏe -> thực phẩm hữu cơ -> kinh tế xanh|Giải thích lựa chọn hiện đại: đồ đắt đỏ, đồ nhập, individualism;Phụ nữ được công nhận hơn, work-life balance, sống độc thân, kết hôn muộn;Hiểu biết tài chính tốt hơn -> tiết kiệm, tránh nợ|{{Higher disposable income}} boosts {{purchasing power}} and {{stimulates consumer spending}}; {{promoting gender equality}} creates {{dual-income families}}, while young people {{delay marriage and childbirth}} to {{optimise personal quality of life}}.|income=thu nhập;welfare=phúc lợi;gender equality=bình đẳng giới|disposable income=thu nhập khả dụng;purchasing power=sức mua;dual-income families=gia đình hai nguồn thu;reduced financial insecurity=giảm bất an tài chính|6:Cha ở nhà, mẹ đi làm: bình đẳng giới, 2 nguồn thu;14:Phụ nữ trong quân đội/cảnh sát: tiến bộ nhận thức;5:Giàu hơn, khỏe hơn nhưng kém hạnh phúc;3:Xã hội lý tưởng: phúc lợi, bình đẳng;1:Phúc lợi giáo dục tăng cơ hội tiếp cận;17:Thu nhập tăng nên mua sắm online nhiều hơn",
        "P7|Bản chất & Nhu cầu con người (Maslow)|Vì sao con người chọn A thay vì B? Nhu cầu nào đứng sau?|Tiện lợi, thỏa mãn tức thì -> chọn fast food, túi nhựa, tin ngắn, giao đồ ăn -> hy sinh lợi ích dài hạn //Được công nhận -> fast fashion, sùng bái người nổi tiếng -> chi tiêu quá mức -> áp lực tài chính //Tham lam, thiếu đạo đức -> lừa dối, bóc lột, phạm tội //Ổn định, an toàn -> ngại nhảy việc, chọn việc nhà nước //Hạnh phúc, đam mê -> bỏ lương cao, chọn trải nghiệm hơn vật chất|Instant gratification = hài lòng ngay mà không phải chờ hay cố gắng;Tháp Maslow: sinh học -> an toàn -> xã hội -> được tôn trọng -> thể hiện bản thân;Đề dạng “tại sao con người chọn…” -> quy về nhu cầu gốc|People {{seek convenience}} and {{instant gratification}}, {{sacrificing long-term benefits for short-term comfort}}; the desire to {{earn social recognition}} drives {{excessive consumption}}, while {{greed}} and a lack of {{moral compass}} lead to crime.|convenience=sự tiện lợi;stability=sự ổn định;passion=đam mê|instant gratification=thỏa mãn tức thì;sacrifice long-term benefits=hy sinh lợi ích dài hạn;pursue personal gain at all costs=vì lợi ích bằng mọi giá;pursue personal passions=theo đuổi đam mê|17:Tiện lợi nên đưa thông tin lên mạng;9:Game = thỏa mãn tức thì;26:Nhu cầu được công nhận -> bắt chước celeb;18:Tham lam, thiếu đạo đức -> tái phạm;5:Nhu cầu hạnh phúc, thỏa mãn;13:Đam mê mạo hiểm: quyền tự do theo đuổi;23:Tiện lợi xe cá nhân nên khó đổi thói quen",
        "P8|Đối tượng: Trẻ em / Thanh thiếu niên / Người già|Mỗi nhóm tuổi dễ tổn thương ở điểm nào?|Trẻ em: nhận thức chưa hoàn thiện, thiếu tự kiểm soát, dễ bắt chước -> nghiện màn hình, xao nhãng học tập //Vị thành niên: khủng hoảng bản dạng, FOMO, áp lực đồng lứa -> so sánh, tự ti, trầm cảm; chạy theo xu hướng -> gánh nặng tài chính cho cha mẹ //Người già: suy giảm thể chất, mất khả năng lao động, khó thích nghi công nghệ -> phụ thuộc, bị cô lập|Não cảm xúc phát triển nhanh hơn vỏ não trước trán -> bốc đồng;Người già truyền đạt kiến thức nhưng khoảng cách thế hệ rộng;Dùng trong CÂU 1 phần explanation|Children have {{underdeveloped cognitive abilities}} and {{lack impulse control}}, teenagers are {{highly vulnerable to peer pressure}} and {{engage in social comparison}}, while older people {{struggle with technological advancements}} and may {{feel socially isolated}}.|teenager=thanh thiếu niên;peer pressure=áp lực đồng lứa;elderly=người cao tuổi|lack impulse control=thiếu tự kiểm soát;identity crisis=khủng hoảng bản dạng;suffer from low self-esteem=tự ti;widen the generation gap=nới rộng khoảng cách thế hệ|8:Tội phạm vị thành niên: não chưa trưởng thành -> phục hồi;9:Trẻ dễ nghiện game;20:Áp lực của cha mẹ lên con;10:Người già: suy giảm thể chất nên ngại tập;12:Trẻ chơi thể thao: dễ bắt chước, thiếu kiểm soát;26:Thanh thiếu niên bắt chước celeb",
        "P9|Chủ nghĩa vật chất, tiêu dùng & nhịp sống nhanh|Nhịp sống dồn dập và vật chất hóa dẫn tới hệ quả gì?|Hectic lifestyle, lịch dày đặc -> ít thời gian cho gia đình, stress, burnout -> sức khỏe tinh thần suy giảm //Truyền thông lãng mạn hóa lối sống xa hoa -> bẫy so sánh xã hội -> chạy theo vật chất để khẳng định vị thế -> nợ nần, lo âu //Consumerism -> sản xuất hàng loạt -> rác thải, fast fashion|Materialism = đánh đồng thành công với của cải;Consumerism = mua sắm vượt nhu cầu thiết yếu;Công nghệ lên ngôi, ít vận động -> béo phì, bệnh tim mạch|{{Hectic lifestyles}} cause {{chronic stress}} and {{burnout}}; media {{romanticises extravagant lifestyles}}, so people {{fall into the social comparison trap}} and {{equate success with material possessions}}, leading to {{financial pressure}}.|stress=căng thẳng;debt=nợ;luxury=xa xỉ|equate success with material possessions=đánh đồng thành công với của cải;fall into the social comparison trap=sa vào bẫy so sánh;generate massive waste=thải lượng rác khổng lồ;a sense of inadequacy=cảm giác không đủ|5:Giàu hơn nhưng kém hạnh phúc;20:Cha mẹ ép con thành công = so sánh xã hội;26:Celeb phô trương xa hoa;6:Lịch làm việc dày nên đổi vai cha mẹ;9:Ít vận động do công nghệ;28:Xe đạp: sống lành mạnh vs tiêu dùng xe",
        "P10|Thất bại hệ thống (Gia đình – Trường – DN – Chính phủ)|Ai chịu trách nhiệm khi vấn đề xã hội xảy ra?|Gia đình: cha mẹ bận, thiếu giám sát -> bạn xấu lôi kéo, thiếu hỗ trợ tinh thần -> stress, vấn đề hành vi //Trường học: dạy lý thuyết, học thuộc, lớp không cá nhân hóa -> thiếu kỹ năng thực tế -> thất nghiệp, năng suất giảm //Doanh nghiệp: ưu tiên lợi nhuận, quảng cáo mạnh -> tiêu dùng quá mức, béo phì, ô nhiễm //Chính phủ: quản lý yếu -> không thực thi quy định -> bất bình đẳng, cản trở phát triển bền vững|Với trường học nêu rõ: không có thực hành lab, dự án thực tế, giải quyết vấn đề đời thực (through A, B and C);4 tác nhân dùng cho mọi đề hỏi nguyên nhân;Dùng cho đề giải thể thao, bảo vệ môi trường|Parents who {{work long hours}} {{lack parental supervision}}; schools {{overemphasise theoretical knowledge}} and {{prioritise memorisation over understanding}}; companies {{maximise profits}} through {{aggressive advertising}}; {{poor governance}} means regulations {{fail to be enforced}}.|parents=cha mẹ;school=trường học;government=chính phủ|lack parental supervision=thiếu giám sát của cha mẹ;rote memorisation=học thuộc lòng;aggressive advertising=quảng cáo tấn công;fail to enforce regulations=không thực thi quy định|8:Tội phạm vị thành niên: thiếu giám sát gia đình;18:Tái phạm: thiếu kỹ năng, hệ thống hỗ trợ yếu;19:Trường thiếu thực hành, nghệ thuật bị bỏ;11:Học online vs lớp truyền thống;7:Học tại nhà: trường không cá nhân hóa;24:Chính phủ thực thi yếu nên loài tuyệt chủng;13:Chính phủ quản lý thể thao nguy hiểm"
    )

    val thinkingFrameworks: List<ThinkingFramework> = rawFrameworks.map { raw ->
        val f = raw.split("|")
        val id = f[0]
        val chainsVn = f[3].split("//").map { branch ->
            branch.split("->").map { it.trim() }
        }
        val chainsEn = (enChains[id] ?: "").split("//").filter { it.isNotBlank() }.map { branch ->
            branch.split("->").map { it.trim() }
        }
        val parseVocab = { s: String ->
            s.split(";").mapNotNull { item ->
                val kv = item.split("=")
                if (kv.size >= 2) VocabPair(kv[0].trim(), kv[1].trim()) else null
            }
        }
        val matched = f[8].split(";").mapNotNull { m ->
            val idx = m.indexOf(":")
            if (idx > 0) MatchedQuestionHint(m.substring(0, idx).trim(), m.substring(idx + 1).trim()) else null
        }
        ThinkingFramework(
            id = id,
            name = f[1],
            question = f[2],
            chainsVn = chainsVn,
            chainsEn = chainsEn,
            background = f[4].split(";").map { it.trim() },
            clozeText = f[5],
            basicVocab = parseVocab(f[6]),
            advancedVocab = parseVocab(f[7]),
            matchedQuestions = matched
        )
    }

    private val rawTemplates = listOf(
        "Mở bài|In an era marked by [hectic lifestyles and rampant materialism], it is widely debated whether [topic]. This essay contends that [your position], for reasons outlined below.",
        "Thân bài – Nguyên nhân|A primary factor behind [phenomenon] is [cause], which frequently results in [effect]. For instance, [specific example].",
        "Thân bài – Hệ quả|This trend not only [effect 1, e.g. fuels stress and burnout] but also [effect 2, e.g. weakens family bonds], thereby [long-term consequence for society].",
        "Thân bài – Giải pháp|To tackle this issue, [agent: governments/employers/schools] should [measure]. By doing so, [immediate benefit], which would ultimately [broader outcome].",
        "Kết bài|In conclusion, although [opposing view or limitation], I firmly believe that [position], since [summary reason]. [Recommendation] is therefore essential for [goal]."
    )

    val sentenceTemplates: List<TemplateSection> = rawTemplates.map { raw ->
        val split = raw.split("|", limit = 2)
        val title = split[0]
        val body = split[1]
        val regex = Regex("(\\[[^\\]]+\\])")
        val segments = mutableListOf<TemplateSegment>()
        var lastIndex = 0
        regex.findAll(body).forEach { match ->
            if (match.range.first > lastIndex) {
                val fixed = body.substring(lastIndex, match.range.first).trim()
                if (fixed.isNotEmpty()) segments.add(TemplateSegment(fixed, isBlank = false))
            }
            segments.add(TemplateSegment(match.value, isBlank = true))
            lastIndex = match.range.last + 1
        }
        if (lastIndex < body.length) {
            val tail = body.substring(lastIndex).trim()
            if (tail.isNotEmpty()) segments.add(TemplateSegment(tail, isBlank = false))
        }
        TemplateSection(title = title, segments = segments)
    }

    private val rawLinking = listOf(
        "Kết quả / Hệ quả (Result)|Young people compare themselves with online ideals; as a result, many develop a sense of inadequacy, which, in turn, leads to anxiety.|As a result=Vì vậy;Consequently=Do đó;Hence / Thus=Vì thế;As a consequence=Hệ quả là;This, in turn, leads to…=Điều này lại dẫn tới…;thereby + V-ing=qua đó…",
        "Tương phản (Contrast)|Public services promote equity; in contrast, private providers deliver higher and more individualised quality.|In contrast=Ngược lại;Conversely=Trái lại;Whereas / While=Trong khi;Nevertheless=Tuy nhiên;By contrast=Đối lập là",
        "Bổ sung (Addition)|Moreover, a hectic lifestyle leaves little time for family, and it also weakens parental supervision.|Moreover=Hơn nữa;Furthermore=Thêm vào đó;In addition=Ngoài ra;Not only… but also…=Không chỉ… mà còn…;Besides=Bên cạnh đó",
        "Nguyên nhân (Cause)|This stems from the fact that media constantly romanticises extravagant lifestyles.|This stems from the fact that…=Điều này bắt nguồn từ việc…;Owing to / Due to=Do…;This is because…=Đó là vì…;One underlying factor is…=Một yếu tố nền tảng là…;Given that…=Xét rằng…",
        "Chuyển ý & Dẫn dắt (Turn to)|Turning to the social side, constant comparison gradually turns into a materialistic mindset.|Turning to…=Chuyển sang…;This gradually turns into…=Điều này dần trở thành…;When it comes to…=Về vấn đề…;Another point worth mentioning is…=Một điểm đáng nói nữa là…;On the one hand… On the other hand…=Một mặt… mặt khác…",
        "Ví dụ (Example)|For instance, young adults who scroll through luxury content often equate success with possessions.|For instance=Ví dụ;A case in point is…=Một ví dụ điển hình là…;To illustrate=Để minh họa;Take… for example=Lấy… làm ví dụ;such as=chẳng hạn như",
        "Nhượng bộ (Concession)|Admittedly, private schools offer better quality; however, they may perpetuate social inequality.|Admittedly=Phải thừa nhận;Although / Despite…=Mặc dù…;It is undeniable that… but…=Không thể phủ nhận… nhưng…;While it is true that…=Dù đúng là…;That said=Tuy vậy",
        "Kết luận (Conclude)|In conclusion, although convenience is tempting, a balanced approach protects long-term well-being.|In conclusion=Tóm lại;All in all=Nhìn chung;To sum up=Tổng kết;Ultimately=Cuối cùng;Therefore=Do đó"
    )

    val linkingGroups: List<LinkingGroup> = rawLinking.map { raw ->
        val f = raw.split("|")
        val phrases = f[2].split(";").mapNotNull { item ->
            val kv = item.split("=")
            if (kv.size >= 2) VocabPair(kv[0].trim(), kv[1].trim()) else null
        }
        LinkingGroup(title = f[0], example = f[1], phrases = phrases)
    }

    val dimensions = listOf(
        DimensionInfo("👤", "Cá nhân"),
        DimensionInfo("👨‍👩‍👧", "Gia đình"),
        DimensionInfo("🏘️", "Xã hội"),
        DimensionInfo("💰", "Kinh tế"),
        DimensionInfo("🏛️", "Chính phủ")
    )

    val fiveDimensionExamples: Map<String, List<String>> = mapOf(
        "Xã hội & Hạnh phúc" to listOf(
            "Constant online comparison leaves individuals with low self-esteem and a sense of inadequacy.",
            "Parents working long hours have less time for children, weakening emotional bonds.",
            "Media glamorisation of wealth pushes communities toward materialistic values.",
            "Excessive spending on status goods creates debt and financial pressure.",
            "Governments can fund counselling services and regulate misleading advertising."
        ),
        "Sức khỏe & Thể thao" to listOf(
            "A sedentary routine raises the risk of obesity and cardiovascular disease.",
            "Families that exercise together build healthier habits in children.",
            "Community sports clubs foster teamwork and reduce social isolation.",
            "A healthier population eases the burden on healthcare spending.",
            "Authorities can build free public facilities and run awareness campaigns."
        ),
        "Giáo dục" to listOf(
            "Learners develop critical thinking through projects rather than rote memorisation.",
            "Parents influence motivation, yet excessive pressure causes stress and burnout.",
            "Equal access to education reduces inequality and strengthens social cohesion.",
            "Practical skills training supplies a productive workforce and lowers unemployment.",
            "Public funding can subsidise tuition and update curricula to match labour demands."
        ),
        "Môi trường & Giao thông" to listOf(
            "Choosing cycling or public transport cuts personal emissions and improves fitness.",
            "Households can reduce waste through recycling and sustainable consumption.",
            "Cross-border problems such as deforestation require international cooperation.",
            "A green transition creates jobs, but sudden fuel bans can harm livelihoods.",
            "Investing in public transport and enforcing regulations curbs pollution and congestion."
        ),
        "Tội phạm & Xã hội" to listOf(
            "Lacking skills and a moral compass, offenders drift back to crime after release.",
            "Weak parental supervision leaves teenagers exposed to bad influences.",
            "Stigma against ex-prisoners blocks reintegration and fuels reoffending.",
            "Vocational training lowers recidivism and saves long-term costs.",
            "Impartial laws combined with rehabilitation improve justice and public safety."
        ),
        "Công nghệ & Khoa học" to listOf(
            "Addictive design prolongs screen time and harms mental well-being.",
            "Children imitate online content, so parental guidance is essential.",
            "Misleading news erodes public trust and deepens social division.",
            "Digital services boost convenience and productivity, yet expose users to fraud.",
            "Data-protection laws and research funding balance innovation with privacy."
        )
    )

    val studyRoadmap2612: List<StudyDayPlan> = listOf(
        StudyDayPlan(1, "Ngày 1 · 16/12", "G1", "P9", "Giới trẻ kém hạnh phúc & Chủ nghĩa vật chất"),
        StudyDayPlan(2, "Ngày 2 · 17/12", "G2", "P7", "Người nổi tiếng, hình mẫu & Nhu cầu Maslow"),
        StudyDayPlan(3, "Ngày 3 · 18/12", "G3", "P6", "Vai trò gia đình, giới & Cuộc sống tốt lên"),
        StudyDayPlan(4, "Ngày 4 · 19/12", "G4", "P3", "Lối sống ít vận động & Mạng xã hội"),
        StudyDayPlan(5, "Ngày 5 · 20/12", "G5", "P1", "Thể thao, đầu tư công – tư & Quyền tự do"),
        StudyDayPlan(6, "Ngày 6 · 21/12", "G6", "P10", "Mô hình học tập, nghệ thuật & Hệ thống trường học"),
        StudyDayPlan(7, "Ngày 7 · 22/12", "G7", "P1", "Chi tiêu công cho giáo dục & Học phí đại học"),
        StudyDayPlan(8, "Ngày 8 · 23/12", "G8", "P4", "Giao thông xanh, đô thị hóa & Thuế nhiên liệu"),
        StudyDayPlan(9, "Ngày 9 · 24/12", "G9", "P2", "Bảo tồn di sản, toàn cầu hóa & Hợp tác quốc tế"),
        StudyDayPlan(10, "Ngày 10 · 25/12", "G10", "P8", "Tội phạm vị thành niên, tái hòa nhập & Công bằng"),
        StudyDayPlan(11, "Ngày 11 · 26/12", "G11", "P5", "Khoa học vũ trụ, quyền riêng tư & Tổng duyệt thi 26/12")
    )
}
