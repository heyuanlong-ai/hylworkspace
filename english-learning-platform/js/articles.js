// Built-in business English article library (original content).
// Each article: key, title, level (CEFR), topics, readMinutes, summaryZh,
// content (paragraphs), vocabulary, keyPhrases, questions.
window.TOPICS = [
  { id: 'meetings',      label: '会议沟通' },
  { id: 'emails',        label: '邮件写作' },
  { id: 'negotiations',  label: '商务谈判' },
  { id: 'presentations', label: '演讲展示' },
  { id: 'customers',     label: '客户沟通' },
  { id: 'projects',      label: '项目管理' },
  { id: 'teamwork',      label: '团队协作' },
  { id: 'leadership',    label: '领导力' },
  { id: 'interviews',    label: '求职面试' },
  { id: 'smalltalk',     label: '日常闲聊' },
  { id: 'finance',       label: '财务预算' },
  { id: 'marketing',     label: '市场营销' },
  { id: 'travel',        label: '出差出行' },
  { id: 'culture',       label: '跨文化沟通' },
  { id: 'remote',        label: '远程办公' },
];

window.BUILT_IN_ARTICLES = [
  {
    key: 'standup',
    title: 'The Monday Morning Stand-up',
    level: 'B1',
    topics: ['meetings', 'teamwork'],
    readMinutes: 4,
    summaryZh: '营销团队开每周站会，Tom 说自己被设计稿卡住了，Sarah 当场帮他解决。',
    content: [
      'It is 9:30 on Monday morning. The marketing team stands in a circle near the whiteboard for their weekly stand-up. Everyone has exactly two minutes to speak.',
      'Sarah, the team lead, goes first. "Last week we finished the spring campaign report. This week I will share it with the sales team. No blockers on my side."',
      'Next is Tom. He looks tired. "I\'m still waiting for the design files. I can\'t start the landing page until I get them. That\'s my blocker."',
      'Sarah writes "design files" on the whiteboard. "Thanks, Tom. I\'ll talk to the design team right after this meeting," she says.',
      'Anna speaks last. She is new to the team, and this is her first stand-up. "I have finished my training, and I\'m ready to take on my first project. I just need someone to review my plan."',
      '"Great," says Sarah. "Tom, once your landing page is done, can you help Anna?" Tom nods.',
      'The meeting ends at 9:42. It was short, but everyone knows what the others are doing, and Tom\'s problem has a solution. As people walk back to their desks, Sarah already has her phone in her hand, calling the design team.'
    ],
    vocabulary: [
      { word: 'stand-up', ipa: '/ˈstænd ʌp/', pos: 'n.', meaning: '站会（站着开的短会）', example: 'The marketing team stands in a circle for their weekly stand-up.' },
      { word: 'blocker', ipa: '/ˈblɒkər/', pos: 'n.', meaning: '阻碍进度的问题', example: "I can't start the landing page until I get them. That's my blocker." },
      { word: 'campaign', ipa: '/kæmˈpeɪn/', pos: 'n.', meaning: '（市场）活动、宣传战役', example: 'Last week we finished the spring campaign report.' },
      { word: 'landing page', ipa: '/ˈlændɪŋ peɪdʒ/', pos: 'n.', meaning: '落地页', example: "I can't start the landing page until I get them." },
      { word: 'take on', ipa: '/teɪk ɒn/', pos: 'phr. v.', meaning: '承担（新任务、新项目）', example: "I'm ready to take on my first project." },
      { word: 'review', ipa: '/rɪˈvjuː/', pos: 'v.', meaning: '审阅、检查', example: 'I just need someone to review my plan.' },
      { word: 'nod', ipa: '/nɒd/', pos: 'v.', meaning: '点头（表示同意）', example: 'Tom nods.' },
      { word: 'solution', ipa: '/səˈluːʃn/', pos: 'n.', meaning: '解决方案', example: "Tom's problem has a solution." }
    ],
    keyPhrases: [
      { phrase: 'No blockers on my side.', meaning: '我这边没有阻碍。' },
      { phrase: 'right after this meeting', meaning: '这个会一结束' },
      { phrase: 'team lead', meaning: '团队负责人' }
    ],
    questions: [
      'What was Tom\'s blocker, and how did the team solve it?',
      'How does your team share progress — meetings, messages, or something else?',
      'What makes a meeting useful, and what makes it a waste of time?'
    ]
  },
  {
    key: 'delayed-shipment',
    title: 'A Delayed Shipment',
    level: 'B1',
    topics: ['customers', 'emails'],
    readMinutes: 5,
    summaryZh: '客户订单被海关扣住，Lisa 用“道歉—解释—方案”的结构写了一封让客户满意的回信。',
    content: [
      'It is Tuesday afternoon, and Lisa is reading an email from an important customer. The subject line says: "Order #4521 – Where is our delivery?"',
      'The customer ordered 500 phone cases two weeks ago. The delivery was supposed to arrive on Friday, but it did not. Lisa checks the tracking number. The package is still at the customs office in Hamburg.',
      'Lisa takes a deep breath. She has some bad news to share, and she wants to do it the right way. First, she says sorry. Second, she explains the reason. Third, she offers a solution. She writes:',
      '"Dear Mr. Weber, Thank you for your message. I\'m very sorry that your order has not arrived yet. The package is currently at customs, and we expect it to clear within two to three days. I understand this delay is a problem for your sales plans. To make up for the waiting time, we would like to offer you a 10% discount on your next order. I will send you an update every day until the package is delivered. Thank you for your patience."',
      'Before she clicks "Send", Lisa reads the email one more time. It is short, clear, and friendly. It does not blame customs, and it does not make excuses.',
      'Two hours later, Mr. Weber replies: "Thank you for the quick answer. We appreciate the daily updates."'
    ],
    vocabulary: [
      { word: 'shipment', ipa: '/ˈʃɪpmənt/', pos: 'n.', meaning: '运输的货物；发货', example: 'Where is our delivery? The shipment is late.' },
      { word: 'subject line', ipa: '/ˈsʌbdʒɪkt laɪn/', pos: 'n.', meaning: '邮件主题行', example: 'The subject line says: "Order #4521 – Where is our delivery?"' },
      { word: 'customs', ipa: '/ˈkʌstəmz/', pos: 'n.', meaning: '海关', example: 'The package is still at the customs office in Hamburg.' },
      { word: 'delay', ipa: '/dɪˈleɪ/', pos: 'n.', meaning: '延误、推迟', example: 'I understand this delay is a problem for your sales plans.' },
      { word: 'make up for', ipa: '/meɪk ʌp fɔːr/', pos: 'phr. v.', meaning: '弥补', example: 'To make up for the waiting time, we would like to offer you a 10% discount.' },
      { word: 'excuse', ipa: '/ɪkˈskjuːs/', pos: 'n.', meaning: '借口', example: 'It does not blame customs, and it does not make excuses.' },
      { word: 'patience', ipa: '/ˈpeɪʃns/', pos: 'n.', meaning: '耐心', example: 'Thank you for your patience.' },
      { word: 'appreciate', ipa: '/əˈpriːʃieɪt/', pos: 'v.', meaning: '感激、感谢', example: 'We appreciate the daily updates.' }
    ],
    keyPhrases: [
      { phrase: 'be supposed to', meaning: '本应、应该' },
      { phrase: 'clear customs', meaning: '清关、通过海关' },
      { phrase: 'Thank you for your patience.', meaning: '感谢您的耐心等待。' }
    ],
    questions: [
      'How did Lisa structure her reply to the customer?',
      'Have you ever had to give a customer bad news? What did you say?',
      'Is it better to apologise first or explain first? Why?'
    ]
  },
  {
    key: 'new-client',
    title: 'First Meeting with a New Client',
    level: 'B1',
    topics: ['customers', 'smalltalk'],
    readMinutes: 4,
    summaryZh: 'David 去机场接新客户，他先用闲聊建立信任，再谈生意，最终赢得好感。',
    content: [
      'On Wednesday morning, David drives to the airport to pick up a new client, Ms. Chen. His company wants to win a contract to build her hotel\'s new website. This is their first face-to-face meeting.',
      'Ms. Chen comes out of the arrivals gate with a small suitcase. David smiles and walks over. "Ms. Chen? I\'m David from BrightWeb. Welcome to London!"',
      '"Please, call me Linda," she says. "How was your flight?" David asks as they walk to the car. "Long, but fine," she answers.',
      'David knows that the first ten minutes are not for business. They are for building trust. So he asks about her trip, the weather in Singapore, and whether this is her first visit to London. They discover that they both love Indian food, and David suggests a restaurant near her hotel.',
      'Only when they are in the car and the conversation is comfortable does David mention the meeting. "We have a room booked at our office for two o\'clock. My designer and my project manager will join us. But there\'s no rush — would you like to stop for a coffee first?"',
      'Linda smiles. "A coffee would be great."',
      'The meeting in the afternoon goes well. Later, Linda tells her assistant, "I like David. He is professional, but he is also easy to talk to."'
    ],
    vocabulary: [
      { word: 'pick up', ipa: '/pɪk ʌp/', pos: 'phr. v.', meaning: '（开车）接人', example: 'David drives to the airport to pick up a new client.' },
      { word: 'contract', ipa: '/ˈkɒntrækt/', pos: 'n.', meaning: '合同', example: 'His company wants to win a contract to build her hotel\'s new website.' },
      { word: 'face-to-face', ipa: '/ˌfeɪs tə ˈfeɪs/', pos: 'adj.', meaning: '面对面的', example: 'This is their first face-to-face meeting.' },
      { word: 'trust', ipa: '/trʌst/', pos: 'n.', meaning: '信任', example: 'The first ten minutes are for building trust.' },
      { word: 'rush', ipa: '/rʌʃ/', pos: 'n.', meaning: '匆忙、赶时间', example: 'There\'s no rush — would you like to stop for a coffee first?' },
      { word: 'book', ipa: '/bʊk/', pos: 'v.', meaning: '预订', example: 'We have a room booked at our office for two o\'clock.' },
      { word: 'professional', ipa: '/prəˈfeʃənl/', pos: 'adj.', meaning: '专业的', example: 'He is professional, but he is also easy to talk to.' },
      { word: 'arrivals', ipa: '/əˈraɪvlz/', pos: 'n.', meaning: '到达（机场到达区）', example: 'Ms. Chen comes out of the arrivals gate.' }
    ],
    keyPhrases: [
      { phrase: 'Please, call me Linda.', meaning: '请叫我 Linda（拉近距离）' },
      { phrase: 'There\'s no rush.', meaning: '不用着急。' },
      { phrase: 'easy to talk to', meaning: '容易沟通、好相处' }
    ],
    questions: [
      'Why did David avoid talking about business at first?',
      'How do you usually start a conversation with a new client?',
      'Is small talk important in business in your country?'
    ]
  },
  {
    key: 'complaint-call',
    title: 'The Customer Complaint',
    level: 'B1+',
    topics: ['customers', 'teamwork'],
    readMinutes: 5,
    summaryZh: '一位客户生气地要求退款，客服经理 Mia 打电话耐心倾听，最终把差评变成了五星好评。',
    content: [
      'It is Friday, and the support inbox is full. One email stands out. A customer, James Park, writes: "Your app deleted half of my notes. This is unacceptable. I want a refund, and I am going to tell everyone on social media."',
      'Mia, the support manager, reads the email twice. Her first feeling is anger. "Our app doesn\'t just delete notes," she thinks. But she knows that an angry reply will only make things worse.',
      'Instead, she calls James. On the phone, her voice is calm. "Mr. Park, I\'m really sorry this happened. I can hear how frustrating it is. Let\'s find out what went wrong together."',
      'James slows down. He explains that his notes disappeared after he updated the app.',
      'Mia asks him to check the "Recently Deleted" folder. The notes are there. James is quiet for a moment. "Oh," he says. "I feel a little stupid now."',
      '"That\'s okay," Mia laughs. "The folder is not easy to find. I\'ll ask our team to make it clearer. And thank you for telling us about this."',
      'James decides not to ask for a refund. A week later, he even leaves a five-star review: "Great support. They actually called me."'
    ],
    vocabulary: [
      { word: 'complaint', ipa: '/kəmˈpleɪnt/', pos: 'n.', meaning: '投诉、抱怨', example: 'Handling a customer complaint is part of the job.' },
      { word: 'refund', ipa: '/ˈriːfʌnd/', pos: 'n.', meaning: '退款', example: 'I want a refund, and I am going to tell everyone on social media.' },
      { word: 'unacceptable', ipa: '/ˌʌnəkˈseptəbl/', pos: 'adj.', meaning: '不可接受的', example: 'This is unacceptable.' },
      { word: 'frustrating', ipa: '/frʌˈstreɪtɪŋ/', pos: 'adj.', meaning: '令人沮丧的', example: 'I can hear how frustrating it is.' },
      { word: 'go wrong', ipa: '/ɡəʊ rɒŋ/', pos: 'phr. v.', meaning: '出错、出问题', example: 'Let\'s find out what went wrong together.' },
      { word: 'calm', ipa: '/kɑːm/', pos: 'adj.', meaning: '平静的', example: 'On the phone, her voice is calm.' },
      { word: 'inbox', ipa: '/ˈɪnbɒks/', pos: 'n.', meaning: '收件箱', example: 'The support inbox is full.' },
      { word: 'review', ipa: '/rɪˈvjuː/', pos: 'n.', meaning: '评价、评论', example: 'A week later, he even leaves a five-star review.' }
    ],
    keyPhrases: [
      { phrase: 'make things worse', meaning: '让情况更糟' },
      { phrase: 'I can hear how frustrating it is.', meaning: '我能理解这有多让人着急。（共情表达）' },
      { phrase: 'leave a review', meaning: '写评价' }
    ],
    questions: [
      'What did Mia do to turn the situation around?',
      'How does your company handle customer complaints?',
      'Would you prefer to call or to email in this situation? Why?'
    ]
  },
  {
    key: 'business-trip',
    title: 'Preparing for a Business Trip',
    level: 'B1+',
    topics: ['travel', 'projects'],
    readMinutes: 4,
    summaryZh: 'Ravi 第一次出差参加展会，他从行程、调研、自我介绍三个方面做准备，经理还建议他留出空闲时间。',
    content: [
      'Next month, Ravi will fly to Berlin for a trade fair. It is his first business trip, and his manager has given him a clear goal: find three new suppliers for the company\'s packaging materials.',
      'Ravi starts by making a list. First, the logistics: flight, hotel, and trade fair tickets. He books a hotel close to the fairground, even though it costs a little more. "It\'s worth it," he thinks. "I don\'t want to waste an hour on the train every morning."',
      'Second, the research. He downloads the list of exhibitors and marks the twelve most interesting ones. He writes one question for each supplier, so he knows what to ask.',
      'Third, the pitch. Ravi will also tell suppliers about his company. He practices a short introduction: "Hello, I\'m Ravi from GreenPack. We produce eco-friendly cosmetics, and we\'re looking for a partner who can supply recycled boxes."',
      'His manager reviews the plan. "Looks good," she says. "One more thing: leave some free time. The best contacts are often the ones you didn\'t plan to meet."',
      'Ravi adds two empty afternoons to his schedule — and, just in case, a pack of business cards and a phone charger.'
    ],
    vocabulary: [
      { word: 'trade fair', ipa: '/treɪd feər/', pos: 'n.', meaning: '贸易展会', example: 'Next month, Ravi will fly to Berlin for a trade fair.' },
      { word: 'supplier', ipa: '/səˈplaɪər/', pos: 'n.', meaning: '供应商', example: 'Find three new suppliers for the company\'s packaging materials.' },
      { word: 'logistics', ipa: '/ləˈdʒɪstɪks/', pos: 'n.', meaning: '后勤、物流安排', example: 'First, the logistics: flight, hotel, and trade fair tickets.' },
      { word: 'exhibitor', ipa: '/ɪɡˈzɪbɪtər/', pos: 'n.', meaning: '参展商', example: 'He downloads the list of exhibitors.' },
      { word: 'pitch', ipa: '/pɪtʃ/', pos: 'n.', meaning: '推销话术、简要介绍', example: 'Third, the pitch. Ravi will also tell suppliers about his company.' },
      { word: 'recycled', ipa: '/ˌriːˈsaɪkld/', pos: 'adj.', meaning: '可回收的、再生利用的', example: 'A partner who can supply recycled boxes.' },
      { word: 'contact', ipa: '/ˈkɒntækt/', pos: 'n.', meaning: '联系人、人脉', example: 'The best contacts are often the ones you didn\'t plan to meet.' },
      { word: 'schedule', ipa: '/ˈʃedjuːl/', pos: 'n.', meaning: '日程安排', example: 'Ravi adds two empty afternoons to his schedule.' }
    ],
    keyPhrases: [
      { phrase: 'It\'s worth it.', meaning: '这是值得的。' },
      { phrase: 'just in case', meaning: '以防万一' },
      { phrase: 'I\'m Ravi from GreenPack.', meaning: '自我介绍句型：我是 XX 公司的 XX。' }
    ],
    questions: [
      'What were Ravi\'s three preparation steps?',
      'What do you always bring on a business trip?',
      'Do you agree with the manager\'s advice about leaving free time?'
    ]
  },
  {
    key: 'project-behind',
    title: 'The Team Project That Fell Behind',
    level: 'B1+',
    topics: ['projects', 'teamwork'],
    readMinutes: 5,
    summaryZh: '项目落后于计划，经理 Omar 不追责而是找原因，团队最后和客户协商分阶段交付。',
    content: [
      'Six weeks ago, the design team started a new project: a mobile app for a bank. The deadline is next Friday. Today, the project manager, Omar, looks at the task board and frowns. Only 60% of the work is done.',
      'He calls a quick meeting. "We have a problem," he says. "We are behind schedule. I want to understand why — not to blame anyone, but to fix it."',
      'Elena, a developer, speaks first. "The requirements changed three times. Every time the bank sends new ideas, we have to redo our work."',
      '"That\'s true," says Omar. "But we also agreed to every change without asking for more time."',
      'The room is silent. Then Paul, the designer, says, "Maybe we need to be honest with the client. We can deliver the most important features by Friday and the rest two weeks later."',
      'Omar likes the idea. They spend the next hour dividing the app into "must-have" and "nice-to-have" features. Then they call the bank.',
      'The bank\'s manager listens carefully. "I\'d rather have a working app with the key features than a broken app with everything," she says. "Let\'s do it."',
      'On Friday, the team delivers. It is not everything they promised six weeks ago, but it works — and this time, the plan is realistic.'
    ],
    vocabulary: [
      { word: 'behind schedule', ipa: '/bɪˈhaɪnd ˈʃedjuːl/', pos: 'phr.', meaning: '落后于计划、进度滞后', example: 'We are behind schedule.' },
      { word: 'frown', ipa: '/fraʊn/', pos: 'v.', meaning: '皱眉', example: 'Omar looks at the task board and frowns.' },
      { word: 'deadline', ipa: '/ˈdedlaɪn/', pos: 'n.', meaning: '截止日期', example: 'The deadline is next Friday.' },
      { word: 'requirement', ipa: '/rɪˈkwaɪəmənt/', pos: 'n.', meaning: '需求', example: 'The requirements changed three times.' },
      { word: 'redo', ipa: '/ˌriːˈduː/', pos: 'v.', meaning: '重做', example: 'Every time the bank sends new ideas, we have to redo our work.' },
      { word: 'must-have', ipa: '/ˈmʌst hæv/', pos: 'n.', meaning: '必不可少的功能', example: 'They divide the app into "must-have" and "nice-to-have" features.' },
      { word: 'deliver', ipa: '/dɪˈlɪvər/', pos: 'v.', meaning: '交付、交付成果', example: 'On Friday, the team delivers.' },
      { word: 'realistic', ipa: '/ˌriːəˈlɪstɪk/', pos: 'adj.', meaning: '现实的、切合实际的', example: 'This time, the plan is realistic.' }
    ],
    keyPhrases: [
      { phrase: 'not to blame anyone, but to fix it', meaning: '不是为了责怪谁，而是为了解决问题' },
      { phrase: 'be honest with the client', meaning: '对客户坦诚' },
      { phrase: 'I\'d rather ... than ...', meaning: '比起……我更愿意……' }
    ],
    questions: [
      'Why did the project fall behind schedule?',
      'Was Paul\'s proposal a good idea? Why or why not?',
      'How do you handle changing requirements in your work?'
    ]
  },
  {
    key: 'budget-review',
    title: 'The Quarterly Budget Review',
    level: 'B2',
    topics: ['finance', 'leadership', 'meetings'],
    readMinutes: 5,
    summaryZh: '市场部超支、销售未达标，CFO Diane 主持季度预算复盘，不追责而是找原因并定下三条行动。',
    content: [
      'The quarterly budget review is rarely anyone\'s favourite meeting, and this one promised to be tougher than usual. The marketing department had spent 18% more than planned, while sales were 5% below target.',
      'CFO Diane Okafor opened with the numbers. "I\'m not here to point fingers," she said. "I\'m here to understand the gap and decide what we do about it."',
      'Marketing director Ben explained that an unplanned product launch had required extra advertising. "The spend was justified," he argued. "The launch brought in two major clients."',
      'Diane nodded. "I don\'t dispute the results. But the budget exists so that the whole company can plan. If marketing overspends, something else has to give."',
      'Sales lead Priya raised a different issue. "Part of the problem is timing. Two big deals will close next quarter, not this one. Our pipeline is healthy."',
      'After an hour of discussion, the team agreed on three actions: marketing would submit a revised forecast for the next quarter; sales would report weekly on the two key deals; and any unplanned spend above $50,000 would need CFO approval.',
      '"It\'s not about punishing anyone," Diane said as the meeting closed. "It\'s about making sure there are no surprises next time."'
    ],
    vocabulary: [
      { word: 'quarterly', ipa: '/ˈkwɔːtəli/', pos: 'adj.', meaning: '季度的', example: 'The quarterly budget review is rarely anyone\'s favourite meeting.' },
      { word: 'point fingers', ipa: '/pɔɪnt ˈfɪŋɡəz/', pos: 'phr. v.', meaning: '指责、怪罪（某人）', example: 'I\'m not here to point fingers.' },
      { word: 'gap', ipa: '/ɡæp/', pos: 'n.', meaning: '差距、缺口', example: 'I\'m here to understand the gap and decide what we do about it.' },
      { word: 'justified', ipa: '/ˈdʒʌstɪfaɪd/', pos: 'adj.', meaning: '有正当理由的', example: 'The spend was justified.' },
      { word: 'overspend', ipa: '/ˌoʊvərˈspend/', pos: 'v.', meaning: '超支', example: 'If marketing overspends, something else has to give.' },
      { word: 'pipeline', ipa: '/ˈpaɪplaɪn/', pos: 'n.', meaning: '销售管线、在途订单', example: 'Our pipeline is healthy.' },
      { word: 'forecast', ipa: '/ˈfɔːrkɑːst/', pos: 'n.', meaning: '预测', example: 'Marketing would submit a revised forecast for the next quarter.' },
      { word: 'approval', ipa: '/əˈpruːvl/', pos: 'n.', meaning: '批准、审批', example: 'Any unplanned spend above $50,000 would need CFO approval.' }
    ],
    keyPhrases: [
      { phrase: 'below target', meaning: '低于目标' },
      { phrase: 'something has to give', meaning: '总得有所取舍' },
      { phrase: 'I don\'t dispute the results.', meaning: '我不否认成果。（委婉反驳）' }
    ],
    questions: [
      'How did Diane keep the meeting constructive instead of blaming people?',
      'How does your company handle budget overruns?',
      'Should marketing have asked for approval before spending the extra money?'
    ]
  },
  {
    key: 'vendor-negotiation',
    title: 'Negotiating a Vendor Contract',
    level: 'B2',
    topics: ['negotiations', 'finance'],
    readMinutes: 5,
    summaryZh: '采购经理 Hannah 和软件供应商在价格上僵持，她用“两年合同 + 年付预付”换来降价和免费培训，双方各取所需。',
    content: [
      'After three months of emails and demos, TechNova was ready to sign a contract with a software vendor. There was just one sticking point: price.',
      'The vendor\'s sales director, Mr. Ruiz, opened with $80,000 a year. TechNova\'s procurement manager, Hannah, had a budget of $60,000.',
      '"That\'s above what we can do," Hannah said calmly. "But let\'s talk about what\'s included. We only need 200 user licences, not 500."',
      'Mr. Ruiz checked his notes. "For 200 licences, I could go to $68,000."',
      'Hannah still shook her head. "Here\'s what I can offer. We\'ll sign for two years instead of one, and we\'ll pay annually in advance. In exchange, we need the price at $62,000, with training included."',
      'Mr. Ruiz was quiet for a moment. A two-year deal meant guaranteed revenue, and upfront payment helped his cash flow. "Training is normally extra," he said. "But if you commit to two years, I\'ll include it — at $64,000."',
      'Hannah smiled. "Deal."',
      'Neither side got exactly what it wanted. But both walked away with something they valued more: Hannah got predictability, and Mr. Ruiz got security. That, in the end, is what a good negotiation looks like.'
    ],
    vocabulary: [
      { word: 'vendor', ipa: '/ˈvendər/', pos: 'n.', meaning: '供应商、卖方', example: 'TechNova was ready to sign a contract with a software vendor.' },
      { word: 'sticking point', ipa: '/ˈstɪkɪŋ pɔɪnt/', pos: 'n.', meaning: '僵局、卡住的争议点', example: 'There was just one sticking point: price.' },
      { word: 'procurement', ipa: '/prəˈkjuːmənt/', pos: 'n.', meaning: '采购', example: 'TechNova\'s procurement manager, Hannah, had a budget of $60,000.' },
      { word: 'licence', ipa: '/ˈlaɪsns/', pos: 'n.', meaning: '许可、使用授权', example: 'We only need 200 user licences, not 500.' },
      { word: 'in advance', ipa: '/ɪn ədˈvɑːns/', pos: 'phr.', meaning: '提前、预先', example: 'We\'ll pay annually in advance.' },
      { word: 'in exchange', ipa: '/ɪn ɪksˈtʃeɪndʒ/', pos: 'phr.', meaning: '作为交换', example: 'In exchange, we need the price at $62,000.' },
      { word: 'cash flow', ipa: '/kæʃ fləʊ/', pos: 'n.', meaning: '现金流', example: 'Upfront payment helped his cash flow.' },
      { word: 'commit', ipa: '/kəˈmɪt/', pos: 'v.', meaning: '承诺、保证', example: 'If you commit to two years, I\'ll include it.' }
    ],
    keyPhrases: [
      { phrase: 'That\'s above what we can do.', meaning: '这超出了我们的承受范围。（委婉拒绝报价）' },
      { phrase: 'Here\'s what I can offer.', meaning: '我可以给出的条件是……（提出反提案）' },
      { phrase: 'walk away with', meaning: '带着（某种收获）离开' }
    ],
    questions: [
      'What trade-offs did each side make in the negotiation?',
      'What would you have done in Hannah\'s position?',
      'Describe your own negotiating style — are you more like Hannah or Mr. Ruiz?'
    ]
  },
  {
    key: 'launch-presentation',
    title: 'The Product Launch Presentation',
    level: 'B2',
    topics: ['presentations', 'marketing'],
    readMinutes: 5,
    summaryZh: 'Julia 用一个客户故事开场，只用三个关键数字，诚实回答提问，最终全票获得 200 万美元资金。',
    content: [
      'Julia had ten minutes to convince the board that the company\'s new app was worth $2 million in funding. She had prepared for two weeks, and she was still nervous.',
      'She did not start with slides. She started with a story. "Last Tuesday, a customer called our support line. She was in tears because she had lost a whole day\'s work. Our app makes sure that never happens."',
      'Only then did she show her first slide. It contained just three numbers: 40,000 users waiting on the waiting list, 12,000 sign-ups in the first month of the beta, and 92% weekly retention.',
      '"I know what you\'re thinking," she said, looking at the CFO. "Can we keep those numbers if we scale? Here\'s our plan."',
      'She spent five minutes on the plan — marketing, hiring, and a conservative financial forecast. She had a backup slide for every question she expected.',
      'The questions came anyway. The CEO asked about competitors. The CTO asked about data security. Julia answered each one briefly and honestly, including one "I don\'t know yet, but we\'ll find out by next month."',
      'When the board voted, the result was unanimous. Afterwards, the CEO told her, "I didn\'t fund the app. I funded the way you presented it."'
    ],
    vocabulary: [
      { word: 'board', ipa: '/bɔːrd/', pos: 'n.', meaning: '董事会', example: 'Julia had ten minutes to convince the board.' },
      { word: 'funding', ipa: '/ˈfʌndɪŋ/', pos: 'n.', meaning: '资金、融资', example: 'The company\'s new app was worth $2 million in funding.' },
      { word: 'in tears', ipa: '/ɪn tɪərz/', pos: 'phr.', meaning: '哭着、泪流满面', example: 'She was in tears because she had lost a whole day\'s work.' },
      { word: 'retention', ipa: '/rɪˈtenʃn/', pos: 'n.', meaning: '留存率', example: '92% weekly retention.' },
      { word: 'scale', ipa: '/skeɪl/', pos: 'v.', meaning: '扩大规模', example: 'Can we keep those numbers if we scale?' },
      { word: 'conservative', ipa: '/kənˈsɜːrvətɪv/', pos: 'adj.', meaning: '保守的、稳妥的', example: 'A conservative financial forecast.' },
      { word: 'unanimous', ipa: '/juˈnænɪməs/', pos: 'adj.', meaning: '一致同意的', example: 'When the board voted, the result was unanimous.' },
      { word: 'backup', ipa: '/ˈbækʌp/', pos: 'adj.', meaning: '备用的、后备的', example: 'She had a backup slide for every question she expected.' }
    ],
    keyPhrases: [
      { phrase: 'convince sb. that ...', meaning: '说服某人相信……' },
      { phrase: 'I know what you\'re thinking.', meaning: '我知道你们在想什么。（预判听众疑虑）' },
      { phrase: 'I don\'t know yet, but we\'ll find out.', meaning: '我还不确定，但我们会查清楚。（诚实应对提问）' }
    ],
    questions: [
      'Why did Julia start her presentation with a story instead of slides?',
      'How do you handle questions you can\'t answer in a presentation?',
      'What makes a business presentation persuasive in your experience?'
    ]
  },
  {
    key: 'culture-misunderstanding',
    title: 'A Misunderstanding Across Cultures',
    level: 'B2',
    topics: ['culture', 'remote', 'teamwork'],
    readMinutes: 5,
    summaryZh: '东京的 Kenji 和纽约的 Rachel 对“I\'ll think about it”理解不同，差点产生误会，最后约定有疑问就直接问。',
    content: [
      'The message arrived at 11 p.m.: "We need to talk tomorrow. This is urgent." When Kenji read it, his stomach tightened. His new colleague in the New York office, Rachel, had never messaged him directly before.',
      'Kenji worked in the Tokyo office of a global logistics company. For the past month, he and Rachel had been working together on a client report. Kenji thought everything was going well. Now he wasn\'t so sure.',
      'The next morning, he joined the video call early. Rachel got straight to the point. "Kenji, I asked for the data three days ago. You said \'I\'ll think about it.\' Did I do something wrong?"',
      'Kenji was surprised. In his experience, "I\'ll think about it" was a polite way of saying the request was difficult. He had assumed Rachel would understand. "I\'m sorry," he said. "I meant that the data was hard to get. I should have told you directly."',
      'Rachel nodded slowly. "I see. In New York, \'I\'ll think about it\' usually means yes, just give me time. So I waited."',
      'They both laughed — a little nervously. Then they agreed on a simple rule: if something was unclear, they would ask, instead of guessing.',
      '"You know," Rachel said at the end of the call, "this is probably the most useful conversation we\'ve had."'
    ],
    vocabulary: [
      { word: 'urgent', ipa: '/ˈɜːrdʒənt/', pos: 'adj.', meaning: '紧急的', example: 'We need to talk tomorrow. This is urgent.' },
      { word: 'get straight to the point', ipa: '/ɡet streɪt tə ðə pɔɪnt/', pos: 'phr. v.', meaning: '直奔主题', example: 'Rachel got straight to the point.' },
      { word: 'assume', ipa: '/əˈsjuːm/', pos: 'v.', meaning: '假定、想当然地认为', example: 'He had assumed Rachel would understand.' },
      { word: 'misunderstanding', ipa: '/ˌmɪsʌndərˈstændɪŋ/', pos: 'n.', meaning: '误解', example: 'A misunderstanding across cultures can damage a working relationship.' },
      { word: 'logistics', ipa: '/ləˈdʒɪstɪks/', pos: 'n.', meaning: '物流', example: 'Kenji worked in the Tokyo office of a global logistics company.' },
      { word: 'directly', ipa: '/dəˈrektli/', pos: 'adv.', meaning: '直接地', example: 'I should have told you directly.' },
      { word: 'guess', ipa: '/ɡes/', pos: 'v.', meaning: '猜测', example: 'If something was unclear, they would ask, instead of guessing.' },
      { word: 'polite', ipa: '/pəˈlaɪt/', pos: 'adj.', meaning: '礼貌的', example: 'It was a polite way of saying the request was difficult.' }
    ],
    keyPhrases: [
      { phrase: 'Did I do something wrong?', meaning: '我做错什么了吗？' },
      { phrase: 'I should have told you directly.', meaning: '我应该直接告诉你的。（表示歉意）' },
      { phrase: 'get straight to the point', meaning: '开门见山' }
    ],
    questions: [
      'What exactly caused the misunderstanding between Kenji and Rachel?',
      'How direct is communication in your workplace, compared with the story?',
      'What rules does your team have for communicating across time zones?'
    ]
  },
  {
    key: 'job-interview',
    title: 'The Job Interview',
    level: 'B2',
    topics: ['interviews', 'leadership'],
    readMinutes: 5,
    summaryZh: 'Marcus 面试时被要求讲一个失败的案例，他坦诚作答并说明学到了什么，最后靠一个反问打动了创始人。',
    content: [
      'After six years at the same company, Marcus had decided it was time to move on. He had an interview at a fintech start-up for a role he really wanted: Head of Partnerships.',
      'The interviewer, the company\'s founder, skipped the usual questions. "Tell me about a partnership you built that failed," she said.',
      'Marcus paused. Most candidates would try to avoid this topic. Instead, he told the truth. "We signed a deal with a major retailer. On paper, it looked perfect. But we never asked their store managers what they needed, so the product just sat in the warehouse."',
      '"What did you learn?" she asked.',
      '"That a partnership is between people, not between logos. Now I always talk to the people who will actually use the product before I sign anything."',
      'The founder smiled and moved on. They talked for another forty minutes — about the company\'s growth, about Marcus\'s management style, and about what he would do in his first ninety days.',
      'At the end, she asked if he had any questions. Marcus did. "What does success look like in this role after one year? And what could make me fail?"',
      'Two days later, he received the offer. The founder later told him that his last question had been the one that convinced her.'
    ],
    vocabulary: [
      { word: 'move on', ipa: '/muːv ɒn/', pos: 'phr. v.', meaning: '（职业上）向前走、跳槽', example: 'Marcus had decided it was time to move on.' },
      { word: 'start-up', ipa: '/ˈstɑːrtʌp/', pos: 'n.', meaning: '创业公司', example: 'He had an interview at a fintech start-up.' },
      { word: 'partnership', ipa: '/ˈpɑːrtnərʃɪp/', pos: 'n.', meaning: '合作关系', example: 'Tell me about a partnership you built that failed.' },
      { word: 'on paper', ipa: '/ɒn ˈpeɪpər/', pos: 'phr.', meaning: '理论上、从纸面上看', example: 'On paper, it looked perfect.' },
      { word: 'candidate', ipa: '/ˈkændɪdət/', pos: 'n.', meaning: '候选人、求职者', example: 'Most candidates would try to avoid this topic.' },
      { word: 'management style', ipa: '/ˈmænɪdʒmənt staɪl/', pos: 'n.', meaning: '管理风格', example: 'They talked about Marcus\'s management style.' },
      { word: 'offer', ipa: '/ˈɒfər/', pos: 'n.', meaning: '录用通知', example: 'Two days later, he received the offer.' },
      { word: 'convince', ipa: '/kənˈvɪns/', pos: 'v.', meaning: '说服、使信服', example: 'His last question had been the one that convinced her.' }
    ],
    keyPhrases: [
      { phrase: 'It\'s time to move on.', meaning: '是时候（换个工作）了。' },
      { phrase: 'What does success look like?', meaning: '成功的标准是什么？（面试反问金句）' },
      { phrase: 'What could make me fail?', meaning: '什么情况会让我失败？（体现主动性）' }
    ],
    questions: [
      'Why do you think Marcus admitted a failure in the interview?',
      'How would you answer "Tell me about a time you failed"?',
      'What questions do you usually ask the interviewer, and why?'
    ]
  },
  {
    key: 'difficult-conversation',
    title: 'Leading a Difficult Conversation',
    level: 'B2+',
    topics: ['leadership', 'teamwork'],
    readMinutes: 6,
    summaryZh: '经理 Daniel 要和表现下滑的工程师 Sofia 谈话，他准备事例、问题和帮助，结果发现问题完全出乎意料。',
    content: [
      'Daniel had been putting off the conversation for a month. One of his best engineers, Sofia, had been missing deadlines and snapping at colleagues. Her work, when she delivered it, was still excellent — which made the situation harder, not easier.',
      'He finally booked a private room for 9 a.m. on Thursday. He had prepared three things: specific examples, a genuine question, and a clear offer of help.',
      '"Sofia," he began, "I want to talk about the last few weeks. You missed the last two sprint deadlines, and on Monday you interrupted Leo twice in the stand-up. That\'s not like you. What\'s going on?"',
      'Sofia looked at the table. Then she said something Daniel hadn\'t expected. "My mother is ill. I\'ve been driving to the hospital every evening. I didn\'t know how to tell you."',
      'Daniel felt relieved and guilty at the same time. "I\'m sorry. Thank you for telling me. Let\'s look at your workload. Can we move the reporting module to next month? And have you spoken to HR about flexible hours?"',
      'They agreed on a temporary reduction in responsibilities, with a check-in in two weeks. No formal warning. No performance plan.',
      'Daniel reflected on it later. He had prepared for a performance problem. The real problem was something else entirely — and he would never have known if he hadn\'t asked.'
    ],
    vocabulary: [
      { word: 'put off', ipa: '/pʊt ɒf/', pos: 'phr. v.', meaning: '推迟、拖延', example: 'Daniel had been putting off the conversation for a month.' },
      { word: 'snap at', ipa: '/snæp æt/', pos: 'phr. v.', meaning: '厉声说话、冲人发火', example: 'Sofia had been missing deadlines and snapping at colleagues.' },
      { word: 'sprint', ipa: '/sprɪnt/', pos: 'n.', meaning: '冲刺迭代（敏捷开发周期）', example: 'You missed the last two sprint deadlines.' },
      { word: 'genuine', ipa: '/ˈdʒenjuɪn/', pos: 'adj.', meaning: '真诚的', example: 'He had prepared specific examples and a genuine question.' },
      { word: 'workload', ipa: '/ˈwɜːrkloʊd/', pos: 'n.', meaning: '工作量', example: 'Let\'s look at your workload.' },
      { word: 'relieved', ipa: '/rɪˈliːvd/', pos: 'adj.', meaning: '松了一口气的', example: 'Daniel felt relieved and guilty at the same time.' },
      { word: 'flexible hours', ipa: '/ˈfleksəbl ˈaʊərz/', pos: 'n.', meaning: '弹性工作时间', example: 'Have you spoken to HR about flexible hours?' },
      { word: 'reflect on', ipa: '/rɪˈflekt ɒn/', pos: 'phr. v.', meaning: '回顾、反思', example: 'Daniel reflected on it later.' }
    ],
    keyPhrases: [
      { phrase: 'That\'s not like you.', meaning: '这不像你平时的样子。（表达关心式开场）' },
      { phrase: 'What\'s going on?', meaning: '发生什么事了？' },
      { phrase: 'I\'m sorry. Thank you for telling me.', meaning: '很遗憾。谢谢你告诉我。（倾听后的回应）' }
    ],
    questions: [
      'How did Daniel prepare for the difficult conversation, and why did it matter?',
      'Why is it important to ask rather than assume when a colleague\'s behaviour changes?',
      'Tell me about a difficult conversation you have had at work. How did it go?'
    ]
  },
  {
    key: 'unclear-email',
    title: 'The Email That Nobody Understood',
    level: 'B1',
    topics: ['emails', 'customers'],
    readMinutes: 4,
    summaryZh: 'Ben 为了显得专业写了一封满是官腔的邮件，客户全看不懂；改成大白话后反而人人感谢。',
    content: [
      'Ben works in customer service. On Monday, his manager asked him to write an email to all customers about a new payment system.',
      'Ben wanted to sound professional, so he wrote: "Please be advised that, pursuant to the upcoming system transition, invoicing procedures will be subject to modification, effective henceforth."',
      'An hour later, the replies started to arrive. "What does this mean?" "Is my card still working?" "Are you closing my account?"',
      'Ben\'s manager read the email and sighed. "Ben, nobody talks like this. Write it like you would say it to a customer on the phone."',
      'Ben tried again: "Hello, we are introducing a new payment system next Monday. Your card will keep working — you don\'t need to do anything. The only change is that your invoice will look a little different. If you have questions, just reply to this email."',
      'This time, only three customers replied — all to say thank you.',
      'Ben learned something important that day: in business writing, simple is not unprofessional. Simple is respectful. It shows that you care about the reader\'s time.'
    ],
    vocabulary: [
      { word: 'be advised', ipa: '/bi ədˈvaɪzd/', pos: 'phr.', meaning: '敬请注意（正式用语）', example: 'Please be advised that the system will change.' },
      { word: 'transition', ipa: '/trænˈzɪʃn/', pos: 'n.', meaning: '过渡、转变', example: 'The upcoming system transition.' },
      { word: 'invoice', ipa: '/ˈɪnvɔɪs/', pos: 'n.', meaning: '发票、账单', example: 'Your invoice will look a little different.' },
      { word: 'sigh', ipa: '/saɪ/', pos: 'v.', meaning: '叹气', example: 'Ben\'s manager read the email and sighed.' },
      { word: 'introduce', ipa: '/ˌɪntrəˈdjuːs/', pos: 'v.', meaning: '引入、推出', example: 'We are introducing a new payment system next Monday.' },
      { word: 'unprofessional', ipa: '/ˌʌnprəˈfeʃənl/', pos: 'adj.', meaning: '不专业的', example: 'Simple is not unprofessional.' },
      { word: 'respectful', ipa: '/rɪˈspektfl/', pos: 'adj.', meaning: '尊重（对方）的', example: 'Simple is respectful.' },
      { word: 'effective', ipa: '/ɪˈfektɪv/', pos: 'adj.', meaning: '生效的、有效的', example: 'The change is effective from next Monday.' }
    ],
    keyPhrases: [
      { phrase: 'sound professional', meaning: '听起来专业' },
      { phrase: 'You don\'t need to do anything.', meaning: '您无需做任何操作。' },
      { phrase: 'care about the reader\'s time', meaning: '在乎读者的时间' }
    ],
    questions: [
      'Why did the first email confuse so many customers?',
      'Do you prefer formal or simple language in work emails? Why?',
      'What makes an email easy to understand?'
    ]
  },
  {
    key: 'coffee-machine',
    title: 'Small Talk at the Coffee Machine',
    level: 'B1',
    topics: ['smalltalk', 'teamwork'],
    readMinutes: 4,
    summaryZh: 'Lin 在咖啡机旁和财务部的 Chris 闲聊了 90 秒，一周后这次闲聊帮她快速拿到了需要的销售数据。',
    content: [
      'It is 10:15, and the office coffee machine is busy. Lin is waiting for her coffee when a man from the finance department walks up. She has seen him before, but she doesn\'t know his name.',
      '"Busy morning?" he asks.',
      '"Very," Lin says. "We have a presentation at noon. How about you?"',
      '"Not too bad. Month-end, so lots of numbers." He smiles. "I\'m Chris, by the way."',
      '"Lin. I\'m in marketing, third floor."',
      '"I know — you made the videos for the spring campaign. They were really good."',
      '"Oh, thanks! That was a fun project." Lin is surprised. She didn\'t think anyone in finance watched the marketing videos.',
      '"Are you presenting today?" Chris asks.',
      '"Yes, to the sales team. I\'m a little nervous, to be honest."',
      '"Don\'t worry. They\'re a friendly group," he says. "Good luck!"',
      'They pick up their coffee and go back to their desks. The conversation took ninety seconds. But the next week, when Lin needs some sales numbers for a report, she knows exactly who to ask — and Chris answers her email within ten minutes.'
    ],
    vocabulary: [
      { word: 'month-end', ipa: '/ˈmʌnθ end/', pos: 'n.', meaning: '月末（财务忙季）', example: 'Month-end, so lots of numbers.' },
      { word: 'by the way', ipa: '/baɪ ðə weɪ/', pos: 'phr.', meaning: '顺便说一下', example: 'I\'m Chris, by the way.' },
      { word: 'campaign', ipa: '/kæmˈpeɪn/', pos: 'n.', meaning: '市场活动', example: 'You made the videos for the spring campaign.' },
      { word: 'present', ipa: '/prɪˈzent/', pos: 'v.', meaning: '做演示、做汇报', example: 'Are you presenting today?' },
      { word: 'nervous', ipa: '/ˈnɜːrvəs/', pos: 'adj.', meaning: '紧张的', example: 'I\'m a little nervous, to be honest.' },
      { word: 'to be honest', ipa: '/tə bi ˈɒnɪst/', pos: 'phr.', meaning: '说实话', example: 'I\'m a little nervous, to be honest.' },
      { word: 'surprised', ipa: '/səˈpraɪzd/', pos: 'adj.', meaning: '惊讶的', example: 'Lin is surprised.' },
      { word: 'within', ipa: '/wɪˈðɪn/', pos: 'prep.', meaning: '在……之内', example: 'Chris answers her email within ten minutes.' }
    ],
    keyPhrases: [
      { phrase: 'Busy morning?', meaning: '今天上午很忙吧？（万能开场）' },
      { phrase: 'I\'m Chris, by the way.', meaning: '对了，我是 Chris。' },
      { phrase: 'Good luck!', meaning: '祝你好运！' }
    ],
    questions: [
      'How did a ninety-second conversation help Lin a week later?',
      'Is small talk easy or difficult for you? Why?',
      'Which topics work well for small talk in your office, and which should be avoided?'
    ]
  },
  {
    key: 'performance-review',
    title: 'The Performance Review Surprise',
    level: 'B2+',
    topics: ['leadership', 'meetings'],
    readMinutes: 5,
    summaryZh: 'Yuki 的年度评估比预期低一级，她没有情绪化，而是用事实和具体问题与经理沟通，争取到明确的改进目标。',
    content: [
      'Yuki had been looking forward to her annual performance review. She had led the migration to the new CRM system, trained forty staff, and cut response times by a third. She expected the top rating.',
      'Her manager, Mr. Tan, began with praise. Then he paused. "However, the rating this year is \'Meets Expectations\'. Not \'Exceeds\'."',
      'Yuki felt her face grow warm. Her first instinct was to list everything she had done. Instead, she took a breath and asked, "Help me understand. Which expectations did I not exceed?"',
      'Mr. Tan hesitated. "Stakeholder feedback. Two department heads said the training sessions felt rushed. And the project went over budget by about 8%."',
      '"Thank you for being specific," Yuki said. "I didn\'t know about the feedback — I wish I had heard it earlier. On the budget, the extra cost came from the licence change that legal required. I have the email trail."',
      'They went through the evidence together. Mr. Tan agreed to note the licence change in the file. He could not change the rating — it had already been calibrated — but he committed to monthly check-ins so there would be no surprises next time.',
      'Walking back to her desk, Yuki felt calmer than she had expected. She had not won. But she had been heard, and she knew exactly what to do differently.'
    ],
    vocabulary: [
      { word: 'performance review', ipa: '/pəˈfɔːrməns rɪˈvjuː/', pos: 'n.', meaning: '绩效评估', example: 'Yuki had been looking forward to her annual performance review.' },
      { word: 'rating', ipa: '/ˈreɪtɪŋ/', pos: 'n.', meaning: '评级、评分', example: 'The rating this year is "Meets Expectations".' },
      { word: 'instinct', ipa: '/ˈɪnstɪŋkt/', pos: 'n.', meaning: '本能、直觉', example: 'Her first instinct was to list everything she had done.' },
      { word: 'stakeholder', ipa: '/ˈsteɪkhoʊldər/', pos: 'n.', meaning: '利益相关方', example: 'Stakeholder feedback mattered for the rating.' },
      { word: 'hesitate', ipa: '/ˈhezɪteɪt/', pos: 'v.', meaning: '犹豫', example: 'Mr. Tan hesitated.' },
      { word: 'over budget', ipa: '/ˈoʊvər ˈbʌdʒɪt/', pos: 'phr.', meaning: '超出预算', example: 'The project went over budget by about 8%.' },
      { word: 'calibrate', ipa: '/ˈkælɪbreɪt/', pos: 'v.', meaning: '校准、统一标准', example: 'It had already been calibrated.' },
      { word: 'commit to', ipa: '/kəˈmɪt tə/', pos: 'phr. v.', meaning: '承诺做到', example: 'He committed to monthly check-ins.' }
    ],
    keyPhrases: [
      { phrase: 'Help me understand.', meaning: '请帮我理解一下。（代替反驳）' },
      { phrase: 'Thank you for being specific.', meaning: '谢谢你说得这么具体。' },
      { phrase: 'I wish I had heard it earlier.', meaning: '我真希望早点听到这个反馈。（表达遗憾而不指责）' }
    ],
    questions: [
      'How did Yuki manage her emotions during the review?',
      'Have you ever disagreed with feedback from a manager? What did you do?',
      'What should a good performance review look like?'
    ]
  }
];
