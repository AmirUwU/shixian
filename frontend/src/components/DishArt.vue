<script setup>
import { computed } from 'vue'

const props = defineProps({
  category: { type: String, default: '家常菜' },
  name: { type: String, default: '' },
})

const special = {
  虾仁豆腐煲: 'tofu',
  鱼香肉丝: 'shredded',
  虾仁滑蛋: 'shrimp',
  香菇鸡肉饼: 'patty',
  洋葱炒牛肉: 'beef',
  糖醋里脊: 'glaze',
  土豆鸡蛋饼: 'pancake',
}

const kind = computed(() => {
  const map = { 家常菜: 'home', 素菜: 'veg', 汤羹: 'soup', 凉菜: 'cold', 主食: 'staple' }
  return special[props.name] || map[props.category] || 'home'
})
</script>

<template>
  <svg class="dish-art" viewBox="0 0 320 240" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <!-- 家常菜：番茄炒蛋 -->
    <g v-if="kind === 'home'">
      <ellipse cx="160" cy="199" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f6e3c9" />
      <path d="M113 116c3-15 17-25 33-24 13 1 23 10 24 22-10 1-19 5-24 13-10-4-22-8-33-11Z" fill="#df6647" />
      <path d="M121 113c6-7 14-11 22-11" stroke="#f19376" stroke-width="4" stroke-linecap="round" />
      <path d="M164 82c11-9 29-8 38 2 8 9 5 23-5 30-11 7-26 2-33-7-5-8-6-18 0-25Z" fill="#f0bd4f" />
      <path d="M175 88c7-3 15-2 21 3" stroke="#ffe08d" stroke-width="5" stroke-linecap="round" />
      <path d="M111 143c13-13 33-11 43 1 8 10 4 24-9 28-15 5-34-2-40-13-3-6-1-11 6-16Z" fill="#f3c65c" />
      <path d="M121 144c6-4 15-5 22-2" stroke="#ffe492" stroke-width="5" stroke-linecap="round" />
      <path d="M157 119c11-12 31-11 42 0 9 10 7 27-5 34-14 8-34 3-43-9-5-8-3-17 6-25Z" fill="#e1694a" />
      <path d="M170 121c7-4 15-3 22 2" stroke="#f49a7e" stroke-width="4" stroke-linecap="round" />
      <path d="M187 163c7-8 21-9 29-2 8 7 7 20-2 26-10 6-24 2-29-6-4-6-3-12 2-18Z" fill="#efb847" />
      <path d="M197 168c5-4 11-5 16-3" stroke="#ffe08d" stroke-width="4" stroke-linecap="round" />
      <path d="M139 154c8-7 20-6 26 2 5 8 0 19-10 21-11 3-23-2-26-10-2-5 3-9 10-13Z" fill="#e7734f" />
      <path d="M151 159c4-1 8 0 11 3" stroke="#f49a7e" stroke-width="3.5" stroke-linecap="round" />
      <g fill="#4e8e61">
        <ellipse cx="149" cy="111" rx="5" ry="9" transform="rotate(32 149 111)" />
        <ellipse cx="183" cy="149" rx="5" ry="8" transform="rotate(-36 183 149)" />
        <ellipse cx="124" cy="176" rx="4" ry="7" transform="rotate(46 124 176)" />
      </g>
      <g fill="#fff4da">
        <circle cx="138" cy="105" r="2" /><circle cx="176" cy="146" r="2" /><circle cx="203" cy="157" r="1.8" />
        <circle cx="156" cy="166" r="1.8" /><circle cx="186" cy="94" r="1.8" />
      </g>
    </g>

    <!-- 素菜：清炒西兰花 -->
    <g v-else-if="kind === 'veg'">
      <ellipse cx="160" cy="199" rx="102" ry="12" fill="#314c36" opacity=".11" />
      <circle cx="160" cy="126" r="99" fill="#f8faef" stroke="#d8e2c8" stroke-width="2" />
      <circle cx="160" cy="126" r="88" stroke="#e8eedb" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#e8efda" />
      <g>
        <path d="M117 124l-8 31c8 5 19 5 27-1l-7-30Z" fill="#a9c788" />
        <circle cx="115" cy="112" r="21" fill="#39734e" /><circle cx="131" cy="103" r="17" fill="#4d8e5d" />
        <circle cx="110" cy="98" r="14" fill="#5a9f6c" /><circle cx="125" cy="119" r="13" fill="#78b17f" />
        <circle cx="105" cy="112" r="4" fill="#83b98a" /><circle cx="131" cy="95" r="3" fill="#8bc190" />
      </g>
      <g>
        <path d="M175 120l-6 29c8 4 17 4 24-1l-5-28Z" fill="#a9c788" />
        <circle cx="179" cy="98" r="20" fill="#3e7b53" /><circle cx="194" cy="110" r="16" fill="#5b9d6c" />
        <circle cx="167" cy="110" r="15" fill="#4a8d5e" /><circle cx="184" cy="86" r="13" fill="#70ad7a" />
        <circle cx="190" cy="101" r="3.5" fill="#8bc190" /><circle cx="174" cy="86" r="3" fill="#8bc190" />
      </g>
      <g>
        <path d="M146 154l-7 25c8 4 18 4 27 0l-5-25Z" fill="#b4cf91" />
        <circle cx="152" cy="149" r="20" fill="#438558" /><circle cx="169" cy="152" r="16" fill="#66a572" />
        <circle cx="141" cy="138" r="13" fill="#74b27f" /><circle cx="159" cy="143" r="3.5" fill="#94c799" />
      </g>
      <g>
        <circle cx="119" cy="161" r="12" fill="#ea9c4f" /><circle cx="119" cy="161" r="6.5" fill="#f6bc78" />
        <circle cx="193" cy="147" r="11" fill="#ea9c4f" /><circle cx="193" cy="147" r="6" fill="#f6bc78" />
        <circle cx="205" cy="168" r="8" fill="#e9944b" /><circle cx="205" cy="168" r="3.5" fill="#f7c085" />
      </g>
      <g fill="#e9d9af">
        <circle cx="135" cy="182" r="2" /><circle cx="168" cy="184" r="2" /><circle cx="108" cy="144" r="1.6" />
        <circle cx="200" cy="126" r="1.8" /><circle cx="147" cy="97" r="1.6" />
      </g>
    </g>

    <!-- 汤羹：一碗热汤 -->
    <g v-else-if="kind === 'soup'">
      <ellipse cx="160" cy="207" rx="99" ry="12" fill="#6d5034" opacity=".10" />
      <g stroke="#c7b49c" stroke-width="6" stroke-linecap="round" opacity=".55">
        <path d="M122 61c-10-11 8-15 0-27" /><path d="M159 52c-10-12 9-17 0-30" /><path d="M197 63c-10-12 8-16 0-28" />
      </g>
      <circle cx="160" cy="143" r="94" fill="#fffaf0" stroke="#eadac1" stroke-width="2" />
      <circle cx="160" cy="143" r="82" stroke="#f1e5d1" stroke-width="1.5" />
      <circle cx="160" cy="143" r="75" fill="#de9844" />
      <circle cx="160" cy="143" r="68" fill="#eab05d" />
      <path d="M117 157c18-10 38-12 58-4 18 7 29 4 37-7" stroke="#f6c978" stroke-width="6" stroke-linecap="round" opacity=".8" />
      <path d="M126 121c11-10 23-12 35-4" stroke="#f6c978" stroke-width="5" stroke-linecap="round" opacity=".8" />
      <g fill="#fff2cf">
        <rect x="128" y="121" width="20" height="20" rx="5" transform="rotate(-12 128 121)" />
        <rect x="175" y="158" width="22" height="20" rx="5" transform="rotate(10 175 158)" />
        <rect x="145" y="166" width="17" height="17" rx="4" transform="rotate(-4 145 166)" />
      </g>
      <path d="M178 105c9-9 25-5 29 7 3 11-5 20-15 20-12 1-21-10-18-19 1-3 2-5 4-8Z" fill="#df6749" />
      <path d="M187 110c6-3 12-1 15 4" stroke="#f3987a" stroke-width="4" stroke-linecap="round" />
      <g fill="#4f8f60">
        <ellipse cx="147" cy="124" rx="13" ry="7" transform="rotate(-28 147 124)" />
        <ellipse cx="194" cy="143" rx="12" ry="6" transform="rotate(25 194 143)" />
        <ellipse cx="156" cy="152" rx="11" ry="5" transform="rotate(18 156 152)" />
        <circle cx="128" cy="157" r="4" /><circle cx="170" cy="129" r="3.5" /><circle cx="185" cy="173" r="3.5" />
      </g>
      <path d="M128 97c6-8 21-7 27 1 5 8-1 19-13 19-11 0-19-10-14-20Z" fill="#ffe8b6" />
      <circle cx="143" cy="102" r="6" fill="#f0b342" />
    </g>

    <!-- 凉菜：凉拌时蔬 -->
    <g v-else-if="kind === 'cold'">
      <ellipse cx="160" cy="199" rx="111" ry="12" fill="#38513e" opacity=".10" />
      <g transform="rotate(-4 160 140)">
        <ellipse cx="160" cy="140" rx="124" ry="82" fill="#fbfbf2" stroke="#d6dfca" stroke-width="2" />
        <ellipse cx="160" cy="140" rx="111" ry="70" fill="#edf1e2" />
      </g>
      <g>
        <circle cx="119" cy="135" r="22" fill="#397a50" /><circle cx="119" cy="135" r="15" fill="#c7dfa9" />
        <g fill="#f1f6dc"><ellipse cx="114" cy="130" rx="2.2" ry="3.5" transform="rotate(-20 114 130)" /><ellipse cx="122" cy="129" rx="2.2" ry="3.5" transform="rotate(20 122 129)" /><ellipse cx="118" cy="137" rx="2.2" ry="3.5" /><ellipse cx="127" cy="136" rx="2.2" ry="3.5" transform="rotate(40 127 136)" /></g>
      </g>
      <g>
        <circle cx="157" cy="119" r="21" fill="#498b5c" /><circle cx="157" cy="119" r="14" fill="#d5e6b8" />
        <g fill="#f4f8e3"><ellipse cx="152" cy="115" rx="2" ry="3.2" transform="rotate(-20 152 115)" /><ellipse cx="160" cy="114" rx="2" ry="3.2" transform="rotate(20 160 114)" /><ellipse cx="156" cy="121" rx="2" ry="3.2" /></g>
      </g>
      <g>
        <circle cx="195" cy="146" r="20" fill="#3c7c52" /><circle cx="195" cy="146" r="13" fill="#cce1ad" />
        <g fill="#f1f6dc"><ellipse cx="191" cy="142" rx="2" ry="3.2" transform="rotate(-20 191 142)" /><ellipse cx="198" cy="142" rx="2" ry="3.2" transform="rotate(20 198 142)" /><ellipse cx="195" cy="149" rx="2" ry="3.2" /></g>
      </g>
      <g>
        <circle cx="158" cy="164" r="19" fill="#4b8d5f" /><circle cx="158" cy="164" r="12.5" fill="#d7e8bb" />
        <circle cx="158" cy="164" r="7" fill="#e1efca" />
      </g>
      <g>
        <circle cx="102" cy="161" r="13" fill="#df6548" /><circle cx="102" cy="161" r="8" fill="#f08b6d" /><path d="M96 159c3-2 7-2 11 0" stroke="#ffb197" stroke-width="3" stroke-linecap="round" />
        <circle cx="208" cy="121" r="12" fill="#e16b4b" /><circle cx="208" cy="121" r="7" fill="#f18b6a" />
      </g>
      <path d="M176 177c15-2 28-11 34-24" stroke="#ee9f52" stroke-width="6" stroke-linecap="round" />
      <path d="M111 111c10-8 19-8 29-3" stroke="#f4b06c" stroke-width="5" stroke-linecap="round" />
      <g fill="#fffdf1">
        <ellipse cx="137" cy="149" rx="2.5" ry="1.3" transform="rotate(24 137 149)" /><ellipse cx="177" cy="140" rx="2.5" ry="1.3" transform="rotate(-22 177 140)" />
        <ellipse cx="136" cy="174" rx="2.4" ry="1.2" transform="rotate(-15 136 174)" /><ellipse cx="178" cy="104" rx="2.4" ry="1.2" transform="rotate(21 178 104)" />
        <ellipse cx="211" cy="161" rx="2.4" ry="1.2" transform="rotate(16 211 161)" /><ellipse cx="108" cy="140" rx="2.4" ry="1.2" />
      </g>
    </g>

    <!-- 新菜：虾仁豆腐煲 -->
    <g v-else-if="kind === 'tofu'">
      <ellipse cx="160" cy="199" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f1d18c" />
      <path d="M100 147c25-33 87-44 132-4" stroke="#f8dfa6" stroke-width="5" stroke-linecap="round" opacity=".75" />
      <path d="M119 188c27 1 59-2 84-13" stroke="#e4b668" stroke-width="4" stroke-linecap="round" opacity=".65" />

      <!-- 煎过的豆腐块 -->
      <g transform="rotate(-11 136 120)">
        <rect x="109" y="96" width="54" height="46" rx="10" fill="#fff9e8" stroke="#e7d3a9" stroke-width="2" />
        <rect x="115" y="128" width="42" height="9" rx="4" fill="#edd28d" opacity=".8" />
        <path d="M120 108c12-4 24-4 34-1" stroke="#fffef7" stroke-width="4" stroke-linecap="round" />
        <circle cx="131" cy="121" r="1.6" fill="#e3c487" /><circle cx="150" cy="116" r="1.5" fill="#e3c487" />
      </g>
      <g transform="rotate(9 174 151)">
        <rect x="148" y="128" width="52" height="44" rx="10" fill="#fff7e2" stroke="#e3cda0" stroke-width="2" />
        <rect x="153" y="159" width="42" height="8" rx="4" fill="#eccf86" opacity=".8" />
        <path d="M158 139c11-3 23-2 31 2" stroke="#fffef4" stroke-width="4" stroke-linecap="round" />
      </g>
      <g transform="rotate(-5 119 166)">
        <rect x="96" y="147" width="46" height="39" rx="9" fill="#fff5dc" stroke="#e0c690" stroke-width="2" />
        <rect x="102" y="173" width="34" height="8" rx="4" fill="#e8c878" opacity=".8" />
        <path d="M105 158c9-4 19-3 27 0" stroke="#fffdf0" stroke-width="3.5" stroke-linecap="round" />
      </g>

      <!-- 虾仁 -->
      <g transform="rotate(14 190 116)">
        <path d="M178 113c6-14 23-18 33-7 8 10 5 24-6 30" stroke="#ed886b" stroke-width="11" stroke-linecap="round" />
        <path d="M183 114c5-8 17-10 24-2 4 6 3 12-2 17" stroke="#ffc3a8" stroke-width="4" stroke-linecap="round" />
        <path d="M180 117l-10 3 6 8Z" fill="#dc6b55" />
      </g>
      <g transform="rotate(-28 141 142)">
        <path d="M127 139c8-13 26-13 35 0 6 10 1 21-10 24" stroke="#f09375" stroke-width="10" stroke-linecap="round" />
        <path d="M132 141c5-7 16-8 22-1 3 5 2 10-2 14" stroke="#ffd0b7" stroke-width="3.5" stroke-linecap="round" />
        <path d="M131 141l-9 4 7 7Z" fill="#df7159" />
      </g>
      <g transform="rotate(20 187 172)">
        <path d="M176 170c6-10 19-11 26-2 5 7 2 16-6 20" stroke="#ee8c6e" stroke-width="9" stroke-linecap="round" />
        <path d="M181 170c4-5 11-5 15 0" stroke="#ffcab0" stroke-width="3" stroke-linecap="round" />
      </g>

      <!-- 香菇、胡萝卜和葱花 -->
      <path d="M197 157c4-12 20-15 30-4-7 7-19 9-30 4Z" fill="#aa7956" />
      <path d="M203 152c7-3 13-2 18 2" stroke="#d9aa82" stroke-width="3" stroke-linecap="round" />
      <g fill="#e99045">
        <rect x="161" y="177" width="8" height="8" rx="2" transform="rotate(18 165 181)" />
        <rect x="213" y="140" width="7" height="7" rx="2" transform="rotate(28 216 144)" />
        <rect x="118" y="132" width="7" height="7" rx="2" transform="rotate(-12 121 135)" />
      </g>
      <g fill="#4f9162">
        <ellipse cx="165" cy="112" rx="6" ry="3" transform="rotate(-28 165 112)" />
        <ellipse cx="157" cy="173" rx="5" ry="2.5" transform="rotate(22 157 173)" />
        <ellipse cx="206" cy="171" rx="5" ry="2.4" transform="rotate(-16 206 171)" />
        <circle cx="182" cy="101" r="2.2" /><circle cx="146" cy="172" r="2" /><circle cx="115" cy="151" r="2.3" />
      </g>
    </g>

    <!-- 新菜：虾仁滑蛋 -->
    <g v-else-if="kind === 'shrimp'">
      <ellipse cx="160" cy="200" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f6e2ae" />
      <g fill="#ffdf8d">
        <ellipse cx="129" cy="126" rx="36" ry="27" transform="rotate(-18 129 126)" />
        <ellipse cx="173" cy="107" rx="39" ry="26" transform="rotate(11 173 107)" />
        <ellipse cx="178" cy="147" rx="39" ry="26" transform="rotate(-9 178 147)" />
        <ellipse cx="130" cy="160" rx="31" ry="22" transform="rotate(16 130 160)" />
        <circle cx="160" cy="134" r="36" />
      </g>
      <g fill="#ffeaa4">
        <ellipse cx="119" cy="119" rx="21" ry="15" transform="rotate(-22 119 119)" />
        <ellipse cx="188" cy="105" rx="20" ry="14" transform="rotate(8 188 105)" />
        <ellipse cx="184" cy="153" rx="22" ry="14" transform="rotate(-12 184 153)" />
        <ellipse cx="140" cy="166" rx="20" ry="13" transform="rotate(10 140 166)" />
      </g>
      <g fill="none" stroke="#fff5c9" stroke-width="4" stroke-linecap="round">
        <path d="M107 134c9-9 21-11 31-6" /><path d="M149 149c7-7 18-8 27-3" />
        <path d="M159 101c8-5 19-4 26 2" /><path d="M190 169c7 1 13-2 18-7" />
      </g>

      <!-- 滑炒虾仁 -->
      <g transform="rotate(-22 132 113)">
        <path d="M117 112c2-15 18-24 32-17 11 5 15 19 8 30-5 8-15 12-24 9" stroke="#ef8b6d" stroke-width="12" stroke-linecap="round" />
        <path d="M122 108c5-8 16-10 23-4 5 5 5 11 2 17" stroke="#ffc7ad" stroke-width="4" stroke-linecap="round" />
        <path d="M131 134l-11 1 7 9Z" fill="#dc6c55" />
      </g>
      <g transform="rotate(18 182 122)">
        <path d="M168 121c2-15 18-24 32-17 11 5 15 19 8 30-5 8-15 12-24 9" stroke="#f09273" stroke-width="12" stroke-linecap="round" />
        <path d="M173 117c5-8 16-10 23-4 5 5 5 11 2 17" stroke="#ffd0b8" stroke-width="4" stroke-linecap="round" />
        <path d="M182 143l-11 1 7 9Z" fill="#df7259" />
      </g>
      <g transform="rotate(-8 151 165)">
        <path d="M137 164c2-14 17-22 29-15 10 5 13 17 7 27" stroke="#ef8d6f" stroke-width="10" stroke-linecap="round" />
        <path d="M142 161c5-6 14-8 20-3 4 4 4 9 1 14" stroke="#ffcdb4" stroke-width="3.5" stroke-linecap="round" />
      </g>
      <g fill="#4f9162">
        <ellipse cx="162" cy="137" rx="6" ry="2.8" transform="rotate(26 162 137)" />
        <ellipse cx="116" cy="153" rx="5" ry="2.4" transform="rotate(-28 116 153)" />
        <ellipse cx="204" cy="148" rx="5" ry="2.4" transform="rotate(18 204 148)" />
        <circle cx="158" cy="96" r="2.2" /><circle cx="206" cy="124" r="2" /><circle cx="158" cy="183" r="2" />
        <circle cx="101" cy="131" r="2.2" /><circle cx="180" cy="167" r="2" />
      </g>
      <g fill="#fff9e5">
        <circle cx="145" cy="103" r="1.6" /><circle cx="176" cy="155" r="1.6" /><circle cx="127" cy="178" r="1.5" />
      </g>
    </g>

    <!-- 新菜：鱼香肉丝 -->
    <g v-else-if="kind === 'shredded'">
      <ellipse cx="160" cy="199" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f4dfbb" />
      <path d="M97 145c29-42 92-52 137-11" stroke="#f9e7c8" stroke-width="6" stroke-linecap="round" opacity=".8" />
      <ellipse cx="158" cy="134" rx="55" ry="37" fill="#e4b77f" opacity=".42" />
      <g fill="#7d5042">
        <path d="M112 127c8-9 20-10 29-3-2 9-13 15-24 11Z" />
        <path d="M174 153c9-6 20-3 25 6-8 7-19 6-25-6Z" />
        <path d="M181 107c8-3 16 0 19 8-7 4-15 2-19-8Z" />
      </g>
      <!-- 酱汁里炒散的肉丝 -->
      <g fill="none" stroke-linecap="round">
        <path d="M100 131c17-17 39-21 59-11 10 5 19 10 27 18" stroke="#a65b38" stroke-width="10" />
        <path d="M111 149c20-13 43-15 63-7 12 5 22 4 36-5" stroke="#bd7047" stroke-width="9" />
        <path d="M118 113c20-12 44-11 63 1" stroke="#c47a4d" stroke-width="9" />
        <path d="M141 160c20-10 39-10 58-23" stroke="#b3653f" stroke-width="9" />
        <path d="M130 166c19-3 37-5 57-2" stroke="#c77e50" stroke-width="7" />
        <path d="M169 95c9 6 19 11 28 19" stroke="#b86a42" stroke-width="7" />
        <path d="M100 131c17-17 39-21 59-11" stroke="#df9a6e" stroke-width="3" opacity=".8" />
        <path d="M111 149c20-13 43-15 63-7" stroke="#edb48b" stroke-width="2.6" opacity=".8" />
        <path d="M118 113c20-12 44-11 63 1" stroke="#edb48b" stroke-width="2.6" opacity=".8" />
        <path d="M141 160c20-10 39-10 58-23" stroke="#e2a177" stroke-width="2.6" opacity=".8" />
      </g>
      <!-- 木耳、青椒和胡萝卜丝 -->
      <g fill="none" stroke-linecap="round">
        <path d="M117 139c12-9 25-10 39-5" stroke="#5e9c69" stroke-width="7" />
        <path d="M177 117c11 0 22 7 28 17" stroke="#5e9c69" stroke-width="7" />
        <path d="M132 171c10-6 23-8 36-6" stroke="#78ad7a" stroke-width="5" />
        <path d="M181 151c11-4 20-10 27-19" stroke="#73a977" stroke-width="6" />
        <path d="M146 117c10 8 18 15 26 25" stroke="#e8984a" stroke-width="5" />
        <path d="M188 144c-7 10-15 19-23 25" stroke="#e8984a" stroke-width="5" />
        <path d="M105 158c10-1 20-4 28-10" stroke="#e8984a" stroke-width="4.5" />
        <path d="M153 101c9 3 17 7 25 13" stroke="#e8984a" stroke-width="4.5" />
      </g>
      <g fill="#f8ebcf">
        <circle cx="124" cy="122" r="2.4" /><circle cx="149" cy="147" r="2.3" /><circle cx="175" cy="135" r="2.5" />
        <circle cx="193" cy="119" r="2.2" /><circle cx="137" cy="160" r="2.2" /><circle cx="160" cy="109" r="2" />
        <circle cx="113" cy="145" r="1.9" /><circle cx="183" cy="165" r="2.1" />
      </g>
    </g>

    <!-- 新菜：香菇鸡肉饼 -->
    <g v-else-if="kind === 'patty'">
      <ellipse cx="160" cy="200" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f5e5c6" />
      <path d="M101 143c24-30 79-41 120-9" stroke="#fbf0d9" stroke-width="6" stroke-linecap="round" opacity=".85" />
      <g transform="rotate(-13 133 116)">
        <ellipse cx="133" cy="120" rx="35" ry="29" fill="#a9633c" opacity=".22" />
        <ellipse cx="131" cy="114" rx="34" ry="29" fill="#d18b4e" stroke="#b56e3c" stroke-width="2" />
        <ellipse cx="131" cy="111" rx="25" ry="19" fill="#e4a560" />
        <path d="M113 110c8-7 20-9 31-4" stroke="#f0bf82" stroke-width="3.5" stroke-linecap="round" />
        <path d="M129 130c8-3 15-2 22 3" stroke="#b66d3f" stroke-width="3" stroke-linecap="round" />
      </g>
      <g transform="rotate(10 190 134)">
        <ellipse cx="190" cy="139" rx="36" ry="30" fill="#a9633c" opacity=".22" />
        <ellipse cx="188" cy="133" rx="35" ry="30" fill="#d79251" stroke="#b8703d" stroke-width="2" />
        <ellipse cx="188" cy="130" rx="26" ry="20" fill="#e7ab68" />
        <path d="M170 129c9-7 21-9 32-4" stroke="#f2c289" stroke-width="3.5" stroke-linecap="round" />
        <path d="M186 150c8-3 16-2 23 3" stroke="#b66d3f" stroke-width="3" stroke-linecap="round" />
      </g>
      <g transform="rotate(4 144 163)">
        <ellipse cx="144" cy="168" rx="33" ry="27" fill="#9e5b37" opacity=".22" />
        <ellipse cx="142" cy="162" rx="32" ry="26" fill="#cc8348" stroke="#ad6738" stroke-width="2" />
        <ellipse cx="142" cy="160" rx="23" ry="17" fill="#dfa05d" />
        <path d="M127 158c7-6 18-7 27-3" stroke="#efba80" stroke-width="3.3" stroke-linecap="round" />
      </g>
      <!-- 香菇丁、胡萝卜丁和香草碎 -->
      <g fill="#8e5c48">
        <ellipse cx="156" cy="106" rx="8" ry="5" transform="rotate(24 156 106)" />
        <ellipse cx="177" cy="155" rx="8" ry="5" transform="rotate(-18 177 155)" />
        <ellipse cx="137" cy="150" rx="6" ry="4" transform="rotate(-20 137 150)" />
      </g>
      <g fill="#e68e46">
        <rect x="145" y="124" width="8" height="8" rx="2" transform="rotate(20 149 128)" />
        <rect x="193" y="117" width="8" height="8" rx="2" transform="rotate(-14 197 121)" />
        <rect x="123" y="171" width="7" height="7" rx="2" transform="rotate(25 126 174)" />
      </g>
      <g fill="#4e9060">
        <ellipse cx="121" cy="126" rx="5" ry="2.6" transform="rotate(-35 121 126)" />
        <ellipse cx="143" cy="108" rx="4.5" ry="2.4" transform="rotate(28 143 108)" />
        <ellipse cx="183" cy="142" rx="5" ry="2.5" transform="rotate(-24 183 142)" />
        <ellipse cx="160" cy="169" rx="5" ry="2.5" transform="rotate(24 160 169)" />
        <circle cx="168" cy="122" r="2.1" /><circle cx="112" cy="151" r="2.2" /><circle cx="204" cy="149" r="2" />
        <circle cx="150" cy="182" r="2" /><circle cx="127" cy="112" r="1.8" />
      </g>
    </g>

    <!-- 新菜：洋葱炒牛肉 -->
    <g v-else-if="kind === 'beef'">
      <ellipse cx="160" cy="200" rx="102" ry="12" fill="#432e22" opacity=".12" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f3dfc0" />
      <ellipse cx="159" cy="133" rx="57" ry="35" fill="#b48360" opacity=".24" />

      <!-- 洋葱片 -->
      <g fill="none" stroke-linecap="round">
        <path d="M100 135c8-24 27-37 50-33" stroke="#d9bfcc" stroke-width="9" />
        <path d="M100 135c8-24 27-37 50-33" stroke="#f9edf1" stroke-width="4" />
        <path d="M171 171c14-16 33-21 53-12" stroke="#d9bfcc" stroke-width="9" />
        <path d="M171 171c14-16 33-21 53-12" stroke="#f9edf1" stroke-width="4" />
        <path d="M143 89c17-12 36-10 51 2" stroke="#ddc3cf" stroke-width="8" />
        <path d="M143 89c17-12 36-10 51 2" stroke="#fbf1f3" stroke-width="3.5" />
        <path d="M96 155c10 18 27 27 48 26" stroke="#d7bcc9" stroke-width="8" />
        <path d="M96 155c10 18 27 27 48 26" stroke="#f9edf1" stroke-width="3.5" />
      </g>

      <!-- 酱炒牛肉片 -->
      <g stroke="#7a4833" stroke-width="1.5">
        <path d="M115 116c10-14 30-17 45-9 11 7 13 21 3 30-13 11-34 11-46 2-7-6-8-15-2-23Z" fill="#9c5b3f" />
        <path d="M169 99c14-9 32-4 40 9 7 12 0 27-14 31-16 5-31-3-36-15-3-10 2-19 10-25Z" fill="#a96747" />
        <path d="M148 141c13-8 31-5 40 6 8 10 3 24-11 29-15 5-32-2-36-14-2-8 1-16 7-21Z" fill="#94563c" />
        <path d="M102 151c11-8 25-5 32 5 5 9-2 19-13 21-12 2-23-5-24-14-1-5 1-9 5-12Z" fill="#a46244" />
        <path d="M135 161c9-4 19-2 24 7 4 8-3 17-12 17-10 0-19-8-18-15 0-4 2-7 6-9Z" fill="#8e5138" />
      </g>
      <g fill="none" stroke="#c58a6d" stroke-width="3" stroke-linecap="round">
        <path d="M128 116c10-7 21-8 31-3" /><path d="M180 106c9-3 19 0 25 7" />
        <path d="M161 146c9-3 18-1 24 5" /><path d="M115 155c7-4 14-3 20 1" />
      </g>

      <!-- 青椒和葱段 -->
      <g fill="#4f905f">
        <path d="M123 139c8-8 21-8 29 1l-3 12c-9 5-19 4-26-2Z" />
        <path d="M179 139c8-4 18 0 23 8l-8 10c-8 1-15-4-18-10Z" />
        <path d="M105 123c6-5 15-5 21 0l-3 10c-7 3-14 1-19-3Z" />
      </g>
      <g fill="#8abd80">
        <path d="M129 140c6-4 13-4 19 0l-2 5c-6 3-12 2-17-1Z" />
        <path d="M184 143c5-2 11 0 14 5l-4 3c-5 1-9-2-11-5Z" />
      </g>
      <g fill="#f6e9c9">
        <circle cx="159" cy="112" r="2.3" /><circle cx="209" cy="147" r="2.1" /><circle cx="129" cy="176" r="2.2" />
        <circle cx="154" cy="175" r="2" /><circle cx="108" cy="143" r="1.9" /><circle cx="188" cy="91" r="1.8" />
      </g>
    </g>

    <!-- 新菜：糖醋里脊 -->
    <g v-else-if="kind === 'glaze'">
      <ellipse cx="160" cy="200" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f8e8cb" />
      <path d="M103 142c2-30 26-55 58-58 35-3 65 17 72 47 7 28-15 52-52 58-38 6-80-8-78-47Z" fill="#c75b3e" />
      <path d="M115 137c11-26 37-41 67-38 17 2 30 11 37 24-17-8-39-8-59 0-19 8-31 16-45 14Z" fill="#d87352" opacity=".85" />

      <!-- 裹汁的里脊条 -->
      <g transform="rotate(-17 151 122)">
        <rect x="108" y="107" width="83" height="25" rx="12.5" fill="#d68b4c" stroke="#a95233" stroke-width="2" />
        <path d="M121 113c19-4 36-2 51 3" stroke="#f5c283" stroke-width="5" stroke-linecap="round" />
        <path d="M117 126c24 2 44 1 62-4" stroke="#a94d31" stroke-width="3" stroke-linecap="round" opacity=".75" />
      </g>
      <g transform="rotate(14 176 138)">
        <rect x="137" y="124" width="80" height="24" rx="12" fill="#d99251" stroke="#ad5736" stroke-width="2" />
        <path d="M150 130c18-4 34-2 50 2" stroke="#f8ca8d" stroke-width="5" stroke-linecap="round" />
        <path d="M147 142c23 2 42 1 59-3" stroke="#ad4e32" stroke-width="3" stroke-linecap="round" opacity=".8" />
      </g>
      <g transform="rotate(-6 151 158)">
        <rect x="115" y="146" width="76" height="23" rx="11.5" fill="#d18649" stroke="#a95434" stroke-width="2" />
        <path d="M129 152c16-4 32-3 46 1" stroke="#f7c587" stroke-width="4.5" stroke-linecap="round" />
        <path d="M124 163c22 1 39 0 57-4" stroke="#aa4f32" stroke-width="3" stroke-linecap="round" opacity=".8" />
      </g>
      <g transform="rotate(27 181 108)">
        <rect x="149" y="99" width="65" height="21" rx="10.5" fill="#da9150" stroke="#aa5435" stroke-width="2" />
        <path d="M161 105c13-3 25-2 37 2" stroke="#f7c98b" stroke-width="4" stroke-linecap="round" />
      </g>

      <!-- 亮汁、芝麻和葱花 -->
      <g fill="none" stroke-linecap="round">
        <path d="M108 153c28-18 51-20 75-9 15 7 27 18 34 34" stroke="#b34a30" stroke-width="5" opacity=".8" />
        <path d="M121 179c23 5 49 3 71-8" stroke="#d46645" stroke-width="4" opacity=".9" />
        <path d="M131 113c12-7 23-9 34-5" stroke="#ef9e77" stroke-width="3" opacity=".8" />
      </g>
      <g fill="#fff1cf">
        <ellipse cx="125" cy="117" rx="2.4" ry="1.3" transform="rotate(28 125 117)" />
        <ellipse cx="151" cy="111" rx="2.4" ry="1.3" transform="rotate(-18 151 111)" />
        <ellipse cx="174" cy="128" rx="2.4" ry="1.3" transform="rotate(24 174 128)" />
        <ellipse cx="195" cy="138" rx="2.4" ry="1.3" transform="rotate(-24 195 138)" />
        <ellipse cx="140" cy="154" rx="2.4" ry="1.3" transform="rotate(-12 140 154)" />
        <ellipse cx="171" cy="162" rx="2.4" ry="1.3" transform="rotate(20 171 162)" />
        <ellipse cx="124" cy="167" rx="2.2" ry="1.2" transform="rotate(12 124 167)" />
        <ellipse cx="185" cy="110" rx="2.2" ry="1.2" transform="rotate(-12 185 110)" />
        <ellipse cx="158" cy="146" rx="2.2" ry="1.2" transform="rotate(18 158 146)" />
        <ellipse cx="205" cy="151" rx="2.2" ry="1.2" transform="rotate(28 205 151)" />
      </g>
      <g fill="#4f9062">
        <ellipse cx="165" cy="101" rx="6" ry="2.6" transform="rotate(25 165 101)" />
        <ellipse cx="128" cy="173" rx="5.5" ry="2.4" transform="rotate(-20 128 173)" />
        <ellipse cx="196" cy="168" rx="5" ry="2.3" transform="rotate(18 196 168)" />
      </g>
    </g>

    <!-- 新菜：土豆鸡蛋饼 -->
    <g v-else-if="kind === 'pancake'">
      <ellipse cx="160" cy="200" rx="102" ry="12" fill="#6b3f2f" opacity=".10" />
      <circle cx="160" cy="126" r="99" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="126" r="89" stroke="#f2e8d7" stroke-width="1.5" />
      <circle cx="160" cy="126" r="81" fill="#f8edcf" />
      <circle cx="160" cy="133" r="64" fill="#9d6131" opacity=".15" />
      <circle cx="160" cy="128" r="61" fill="#e0a049" stroke="#c8853c" stroke-width="2.5" />
      <circle cx="160" cy="128" r="54" fill="#f3c566" />
      <path d="M118 114c12-21 33-34 57-34" stroke="#ffdc8c" stroke-width="5" stroke-linecap="round" opacity=".9" />
      <g fill="#d89347" opacity=".72">
        <ellipse cx="134" cy="109" rx="12" ry="8" transform="rotate(-26 134 109)" />
        <ellipse cx="175" cy="101" rx="10" ry="7" transform="rotate(18 175 101)" />
        <ellipse cx="194" cy="137" rx="12" ry="8" transform="rotate(-18 194 137)" />
        <ellipse cx="151" cy="146" rx="13" ry="9" transform="rotate(22 151 146)" />
        <ellipse cx="142" cy="170" rx="11" ry="7" transform="rotate(-14 142 170)" />
        <ellipse cx="180" cy="168" rx="10" ry="7" transform="rotate(25 180 168)" />
      </g>
      <g fill="#ffe09a">
        <ellipse cx="128" cy="135" rx="9" ry="5" transform="rotate(-15 128 135)" opacity=".9" />
        <ellipse cx="172" cy="123" rx="11" ry="6" transform="rotate(28 172 123)" opacity=".9" />
        <ellipse cx="154" cy="164" rx="9" ry="5" transform="rotate(-24 154 164)" opacity=".9" />
      </g>
      <g transform="rotate(-3 160 129)">
        <path d="M104 131c18-28 76-42 108-5 13 15 9 37-9 49-28 18-76 12-96-8-8-9-10-23-3-36Z" fill="none" stroke="#d99243" stroke-width="2" opacity=".55" stroke-dasharray="2 7" stroke-linecap="round" />
      </g>
      <!-- 土豆丝、胡萝卜丁和葱花 -->
      <g fill="none" stroke-linecap="round">
        <path d="M119 146c13-8 22-9 33-4" stroke="#ffe3a1" stroke-width="4" />
        <path d="M147 112c10-6 19-7 29-4" stroke="#ffe3a1" stroke-width="4" />
        <path d="M160 155c12-5 23-3 33 5" stroke="#ffe3a1" stroke-width="4" />
        <path d="M128 163c8-2 15-1 21 4" stroke="#f1b868" stroke-width="3.5" />
        <path d="M180 131c7-1 13 1 19 5" stroke="#f1b868" stroke-width="3.5" />
        <path d="M142 132c8 1 14 4 20 10" stroke="#ffe3a1" stroke-width="3.5" />
      </g>
      <g fill="#e88941">
        <rect x="137" y="120" width="8" height="8" rx="2" transform="rotate(18 141 124)" />
        <rect x="178" y="150" width="8" height="8" rx="2" transform="rotate(-14 182 154)" />
        <rect x="121" y="154" width="7" height="7" rx="2" transform="rotate(24 124 157)" />
        <rect x="183" y="112" width="7" height="7" rx="2" transform="rotate(-22 186 115)" />
        <rect x="151" y="176" width="7" height="7" rx="2" transform="rotate(12 154 179)" />
      </g>
      <g fill="#4f9062">
        <ellipse cx="151" cy="106" rx="5.5" ry="2.8" transform="rotate(24 151 106)" />
        <ellipse cx="192" cy="144" rx="5.5" ry="2.6" transform="rotate(-28 192 144)" />
        <ellipse cx="134" cy="168" rx="5.5" ry="2.6" transform="rotate(30 134 168)" />
        <ellipse cx="171" cy="172" rx="5" ry="2.4" transform="rotate(-18 171 172)" />
        <ellipse cx="129" cy="125" rx="4.5" ry="2.3" transform="rotate(-36 129 125)" />
        <ellipse cx="167" cy="140" rx="4.5" ry="2.3" transform="rotate(18 167 140)" />
        <circle cx="111" cy="146" r="2.2" /><circle cx="144" cy="94" r="2.1" /><circle cx="205" cy="122" r="2.1" />
        <circle cx="160" cy="186" r="2.1" /><circle cx="184" cy="162" r="1.9" /><circle cx="115" cy="112" r="1.8" />
      </g>
      <g fill="#fff9e7">
        <circle cx="148" cy="115" r="1.5" /><circle cx="177" cy="157" r="1.5" /><circle cx="126" cy="142" r="1.4" />
        <circle cx="150" cy="160" r="1.5" /><circle cx="196" cy="127" r="1.4" />
      </g>
    </g>

    <!-- 主食：一碗面 -->
    <g v-else>
      <ellipse cx="160" cy="205" rx="100" ry="12" fill="#6d5034" opacity=".10" />
      <circle cx="160" cy="136" r="98" fill="#fffaf0" stroke="#ead9bf" stroke-width="2" />
      <circle cx="160" cy="136" r="87" stroke="#f1e6d3" stroke-width="1.5" />
      <circle cx="160" cy="136" r="79" fill="#d9924f" />
      <circle cx="160" cy="136" r="72" fill="#e8aa5b" />
      <g stroke="#f9d98e" stroke-width="5" stroke-linecap="round">
        <path d="M112 130c10-19 33-28 58-24 28 4 41 18 37 34-4 18-29 30-59 29-25 0-48-10-49-24-1-6 3-11 13-15Z" />
        <path d="M125 126c13-16 33-20 51-15 21 5 30 18 23 30-8 14-29 20-50 17-18-2-33-12-31-21 1-4 3-8 7-11Z" />
        <path d="M144 115c17 2 29 13 29 24s-12 19-27 17c-14-2-24-11-22-21 1-7 9-15 20-20Z" />
      </g>
      <g>
        <path d="M185 132c9-11 30-10 38 2 7 10 0 25-14 27-14 2-28-8-28-19 0-4 1-7 4-10Z" fill="#fff7e4" />
        <circle cx="208" cy="143" r="10" fill="#f1b13d" /><path d="M202 140c3-2 7-3 11-2" stroke="#ffda7d" stroke-width="3" stroke-linecap="round" />
      </g>
      <g fill="#4d8d5d">
        <ellipse cx="128" cy="144" rx="11" ry="5.5" transform="rotate(-24 128 144)" />
        <ellipse cx="163" cy="173" rx="10" ry="5" transform="rotate(14 163 173)" />
        <circle cx="144" cy="103" r="3.4" /><circle cx="121" cy="123" r="3" /><circle cx="190" cy="171" r="3" />
        <circle cx="174" cy="112" r="3" /><circle cx="149" cy="154" r="3" />
      </g>
      <g fill="#fff4dc">
        <circle cx="137" cy="119" r="2" /><circle cx="180" cy="156" r="2" /><circle cx="199" cy="120" r="1.8" />
      </g>
    </g>
  </svg>
</template>

<style scoped>
.dish-art {
  display: block;
  width: 100%;
  height: auto;
  overflow: visible;
}
</style>
