import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../../store/appStore";
import {connect} from "react-redux";
import {stats} from "../../../../http/http";
import {Line, LineChart, XAxis, YAxis} from "recharts";
import './Graphs.css'
import {Button, FormControl, InputLabel, MenuItem, Select} from "@material-ui/core";

interface IProps extends StateProps {
    selected: boolean
    values: string[]
    queries: string[]
}

const timestamps : number[] = [3600000, 21600000, 43200000, 86400000, 604800000, 2592000000, 15552000000, 31556952000, 63113904000]

const Graphs: FC<IProps> = (props: IProps) => {

    const [data, setData] = useState([])
    const [type, setType] = useState<string>('GAE_INST')
    const [time, setTime] = useState<number>(21600000)

    useEffect(() => {
        stats(props.token, type, 'pt', Date.now() - time).then(
            res => {
                setData(res.data)
            }
        )
    }, [type, time])

    useEffect(() => {
        console.log(data)
    }, [data])

    const parser = (secs: number) => {
        let d: Date = new Date(secs * 1000)
        return `${d.getDay()}/${d.getMonth()}/${d.getFullYear()} ${d.getHours()}:${d.getMinutes()}`
    }

    const changeGraph = (event: React.ChangeEvent<{ value: unknown }>) => {
        setType(event.target.value as string);
    }

    const changeTime = (event: React.ChangeEvent<{ value: unknown }>) => {
        setTime(event.target.value as number)
    }

    return (
        <div>
            <div className='graph-flex-wrapper'>
                <FormControl className='select-flex-wrapper'>
                    <InputLabel>Type</InputLabel>
                    <Select onChange={changeGraph} value={type}>
                        {props.values.map((v: string, index: number) => (
                            <MenuItem value={props.queries[index]}>{v}</MenuItem>
                        ))}
                    </Select>
                </FormControl>
                <FormControl className='select-flex-wrapper'>
                    <InputLabel>Time</InputLabel>
                    <Select onChange={changeTime} value={time}>
                        {props.idiom.graphs.timestamps.map((t: string, index: number) => (
                            <MenuItem value={timestamps[index]}>{t}</MenuItem>
                        ))}
                    </Select>
                </FormControl>
                <Button className='graph-button-wrapper'>CLICKME</Button>
            </div>
            <LineChart width={1000} height={400} data={data} syncId="test">
                <XAxis angle={-45} orientation={"bottom"} type="number" dataKey="timestamp" height={40}
                       domain={['dataMin', 'dataMax']} tickFormatter={parser}/>
                <YAxis type="number" dataKey="idle" width={80}/>
                <Line type="monotone" dataKey="active" stroke="#3e8e41" dot={false}/>
                <Line type="monotone" dataKey="idle" stroke="#ff7300" dot={false}/>
                <Line type="monotone" dataKey="lameduck" stroke="#0020b3" dot={false}/>
                <Line type="monotone" dataKey="loading" stroke="#f5e900" dot={false}/>
            </LineChart>
        </div>
    );
}

export default connect(stateToProps)(Graphs);
