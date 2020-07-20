import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import './FAQS.css'

interface IProps extends IdiomProps {
}

interface Faq {
    question: string
    answer: string
}

const FAQS: FC<IProps> = (props) => {

    const [faqs, setFaqs] = useState<Faq[]>(require(`./../../../assets/faqs-${props.idiom.idiom}.json`))

    useEffect(() => {
        setFaqs(require(`./../../../assets/faqs-${props.idiom.idiom}.json`))
    }, [props.idiom])

    return (
        <div className='faqs-wrapper'>
            {faqs.map((faq, index) => (
                <div>
                    <p className='question-wrapper'>{index + 1}- {faq.question}</p>
                    <p className='answer-wrapper'>{faq.answer}</p>
                    <br/>
                </div>
            ))}
        </div>
    )
}

export default connect(idiomToProps)(FAQS)
  